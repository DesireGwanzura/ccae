package org.enviro.ccae.execution.domain;

public enum ExecutionStatus {
    QUEUED,
    CLONING_SOURCE,
    BUILDING,
    TESTING,
    SUCCESS,
    FAILED,
    TIMED_OUT
}
