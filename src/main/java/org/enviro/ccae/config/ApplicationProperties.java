package org.enviro.ccae.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Properties specific to Ccae.
 */
@ConfigurationProperties(prefix = "application", ignoreUnknownFields = false)
public class ApplicationProperties {
}
