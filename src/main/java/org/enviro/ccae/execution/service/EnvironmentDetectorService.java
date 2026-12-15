package org.enviro.ccae.execution.service;

import org.enviro.ccae.execution.domain.BuildToolType;
import org.springframework.stereotype.Service;

@Service
public class EnvironmentDetectorService {

    public BuildToolType detectBuildTool(String sourceLocation) {
        if (sourceLocation == null) {
            return BuildToolType.UNKNOWN;
        }
        String lower = sourceLocation.toLowerCase();
        if (lower.contains("gradle") || lower.endsWith(".gradle") || lower.endsWith(".gradle.kts")) {
            return BuildToolType.GRADLE;
        }
        if (lower.contains("maven") || lower.endsWith("pom.xml")) {
            return BuildToolType.MAVEN;
        }
        // Default fall-back assumption for Java repositories
        return BuildToolType.MAVEN;
    }
}
