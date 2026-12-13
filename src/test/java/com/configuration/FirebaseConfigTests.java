package com.configuration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class FirebaseConfigTests {

    @Test
    void emptyCredentialTemplateDoesNotPreventStartup() {
        FirebaseConfig config = new FirebaseConfig();
        config.setCredentials(new FirebaseConfig.Credentials("security/google/firebase/firebase-service-account.json"));

        assertDoesNotThrow(() -> config.initFirebase().run());
        assertFalse(config.isInit());
    }
}
