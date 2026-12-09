package org.enviro.ccae.common.exception;

import java.util.Objects;
import org.springframework.http.HttpStatus;

public class BusinessRuleViolationException extends CcaeException {

    public BusinessRuleViolationException(String errorCode, String detail) {
        super(
            HttpStatus.UNPROCESSABLE_ENTITY,
            "Business rule violation",
            Objects.requireNonNull(errorCode, "errorCode must not be null"),
            detail
        );
    }
}
