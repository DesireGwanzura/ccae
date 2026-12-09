package org.enviro.ccae;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.enviro.ccae.config.AsyncSyncConfiguration;
import org.enviro.ccae.config.DatabaseTestcontainer;
import org.enviro.ccae.config.MailTestConfiguration;
import org.enviro.ccae.config.RedisTestContainer;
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
        MailTestConfiguration.class,
        org.enviro.ccae.config.JacksonHibernateConfiguration.class,
        DatabaseTestcontainer.class,
        RedisTestContainer.class,
    }
)
public @interface IntegrationTest {}
