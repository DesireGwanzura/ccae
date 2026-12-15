package org.enviro.ccae.execution.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ExecutionJobNotFoundException extends RuntimeException {
    public ExecutionJobNotFoundException(Long id) {
        super("Execution job not found with id: " + id);
    }
}
