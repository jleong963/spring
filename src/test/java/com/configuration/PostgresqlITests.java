package com.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import com.modal.Email;
import com.repo.EmailRepo;

import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockProvider;

@SpringBootTest
@ActiveProfiles({"test", "postgresql"})
@EnabledIfEnvironmentVariable(named = "RUN_POSTGRES_INTEGRATION", matches = "true")
class PostgresqlITests {
    @Autowired ApplicationContext context;
    @Autowired DataSource dataSource;
    @Autowired EmailRepo emails;
    @Autowired JobOperator jobOperator;
    @Autowired @Qualifier("sampleJob") Job sampleJob;
    @Autowired LockProvider lockProvider;

    @Test
    void validatesSchemaAndCommitsJpaAndEnversWrites() {
        assertFalse(context.containsBean("startupScriptRunner"), "MySQL scripts must not run on PostgreSQL");
        var jdbc = new JdbcTemplate(dataSource);
        var saved = emails.save(Email.builder()
                .sender("sender@example.invalid")
                .receiver("receiver@example.invalid")
                .subject("PostgreSQL integration")
                .body("No email is sent by this test.")
                .build());
        assertEquals("PostgreSQL integration", emails.findById(saved.getMail_id()).orElseThrow().getSubject());
        assertEquals(1, jdbc.queryForObject("select count(*) from email_aud where mail_id = ?",
                Integer.class, saved.getMail_id()));
    }

    @Test
    void persistsBatchExecutionAndAcquiresSchedulerLock() throws Exception {
        var params = new JobParametersBuilder().addString("test", UUID.randomUUID().toString()).toJobParameters();
        var execution = jobOperator.start(sampleJob, params);
        assertEquals(BatchStatus.COMPLETED, execution.getStatus());
        assertEquals("COMPLETED", new JdbcTemplate(dataSource).queryForObject(
                "select status from batch_job_execution where job_execution_id = ?",
                String.class, execution.getId()));
        var lock = lockProvider.lock(new LockConfiguration(
                Instant.now(), "pg-" + UUID.randomUUID(), Duration.ofMinutes(1), Duration.ZERO));
        assertTrue(lock.isPresent());
        lock.orElseThrow().unlock();
    }
}
