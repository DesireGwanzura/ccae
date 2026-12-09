package org.enviro.ccae.common.exception;

import org.springframework.http.HttpStatus;

public class ResourceConflictException extends CcaeException {

    public ResourceConflictException(String detail) {
        super(
            HttpStatus.CONFLICT,
            "Resource conflict",
            "RESOURCE_CONFLICT",
            detail
        );
    }
}
