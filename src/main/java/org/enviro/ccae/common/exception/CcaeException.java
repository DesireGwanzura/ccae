package org.enviro.ccae.common.exception;

import java.io.Serial;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;
import tech.jhipster.web.rest.errors.ProblemDetailWithCause;
import tech.jhipster.web.rest.errors.ProblemDetailWithCause.ProblemDetailWithCauseBuilder;

public abstract class CcaeException extends ErrorResponseException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String errorCode;

    protected CcaeException(HttpStatus status, String title, String errorCode, String detail) {
        super(status, createProblem(status, title, errorCode, detail), null);
        this.errorCode = errorCode;
    }

    private static ProblemDetailWithCause createProblem(
        HttpStatus status,
        String title,
        String errorCode,
        String detail
    ) {
        ProblemDetailWithCause problem = ProblemDetailWithCauseBuilder.instance()
            .withStatus(status.value())
            .withType(URI.create("urn:ccae:problem:" + errorCode.toLowerCase().replace('_', '-')))
            .withTitle(title)
            .withProperty("code", errorCode)
            .withProperty("message", "error.ccae." + errorCode)
            .build();

        problem.setDetail(detail);
        return problem;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
