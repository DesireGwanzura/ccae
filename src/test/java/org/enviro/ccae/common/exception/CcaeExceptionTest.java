package org.enviro.ccae.common.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class CcaeExceptionTest {

    @Test
    void shouldCreateNotFoundProblemDetails() {
        ResourceNotFoundException exception = new ResourceNotFoundException("Assessment", "ASM-001");

        assertThat(exception.getStatusCode().value()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(exception.getErrorCode()).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat(exception.getBody().getDetail()).contains("Assessment");
        assertThat(exception.getBody().getDetail()).contains("ASM-001");
        assertThat(exception.getBody().getProperties()).containsEntry("code", "RESOURCE_NOT_FOUND");
    }

    @Test
    void shouldCreateConflictProblemDetails() {
        ResourceConflictException exception = new ResourceConflictException("The assessment is already finalised.");

        assertThat(exception.getStatusCode().value()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(exception.getErrorCode()).isEqualTo("RESOURCE_CONFLICT");
        assertThat(exception.getBody().getDetail()).isEqualTo("The assessment is already finalised.");
    }

    @Test
    void shouldCreateBusinessRuleViolationProblemDetails() {
        BusinessRuleViolationException exception = new BusinessRuleViolationException(
            "ASSESSMENT_NOT_READY",
            "The assessment has not completed verification."
        );

        assertThat(exception.getStatusCode().value()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY.value());
        assertThat(exception.getErrorCode()).isEqualTo("ASSESSMENT_NOT_READY");
        assertThat(exception.getBody().getProperties()).containsEntry("code", "ASSESSMENT_NOT_READY");
    }
}
