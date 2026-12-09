package org.enviro.ccae.common.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends CcaeException {

    public ResourceNotFoundException(String resourceType, String resourceId) {
        super(
            HttpStatus.NOT_FOUND,
            "Resource not found",
            "RESOURCE_NOT_FOUND",
            resourceType + " with identifier '" + resourceId + "' was not found."
        );
    }
}
