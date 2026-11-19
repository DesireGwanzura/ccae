package org.enviro.cca;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.enviro.cca.config.AsyncSyncConfiguration;
import org.enviro.cca.config.DatabaseTestcontainer;
import org.enviro.cca.config.RedisTestContainer;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        CcaeApp.class,
        AsyncSyncConfiguration.class,
        org.enviro.cca.config.JacksonHibernateConfiguration.class,
        DatabaseTestcontainer.class,
        RedisTestContainer.class,
    }
)
public @interface IntegrationTest {}
