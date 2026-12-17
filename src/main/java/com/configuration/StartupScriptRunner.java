package com.configuration;
import com.utilities.LogUtil;

import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Comparator;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import com.repo.JdbcRepo;

@Slf4j
@Component
@Profile("!postgresql") // PostgreSQL bootstrap uses Spring SQL initialization before JPA.
public class StartupScriptRunner {

	private final JdbcRepo jdbcRepo;

	public StartupScriptRunner(JdbcRepo jdbcRepo) {
		this.jdbcRepo = jdbcRepo;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void executeStartupScript() {
		int successCount = 0, failCount = 0;
		try {
			// Automate run script located at classpath once JPA done execution
			Resource[] scripts = new PathMatchingResourcePatternResolver()
					.getResources("classpath*:db_script/*.sql");
			if (scripts == null || scripts.length == 0) {
				log.info("No startup SQL scripts found in classpath:db_script/");
				return;
			}
			// Sort scripts by filename, handling null filenames safely
			Arrays.sort(scripts, Comparator.comparing(
					r -> {
						String f = r.getFilename();
						return f == null ? "" : f;
					}));
			log.info("Found {} SQL script(s) to execute", scripts.length);
			for (Resource script : scripts) {
				try {
					log.info("Executing script: {}", script.getFilename());
					jdbcRepo.runScriptFile(log, script);
					successCount++;
				} catch (Throwable e) {
					failCount++;
					LogUtil.logError(log, e);
				}
			}

			log.info("Startup script execution completed. Success: {}, Failed: {}", successCount, failCount);

			if (failCount > 0) {
				log.warn("Some startup scripts failed. Please check the logs above.");
			}
		} catch (Throwable e) {
			LogUtil.logError(log, e);
		}
	}
}
