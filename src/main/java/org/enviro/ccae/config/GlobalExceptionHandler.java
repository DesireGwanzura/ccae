package org.enviro.ccae.config;

import org.enviro.ccae.assessment.exception.AssessmentNotFoundException;
import org.enviro.ccae.assignment.exception.AssignmentNotFoundException;
import org.enviro.ccae.execution.exception.ExecutionJobNotFoundException;
import org.enviro.ccae.reporting.exception.ReportNotFoundException;
import org.enviro.ccae.review.exception.ReviewNotFoundException;
import org.enviro.ccae.submission.exception.InvalidSubmissionException;
import org.enviro.ccae.submission.exception.SubmissionNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorResponse(
            int status,
            String error,
            String message,
            OffsetDateTime timestamp
    ) {}

    @ExceptionHandler({
            AssignmentNotFoundException.class,
            SubmissionNotFoundException.class,
            ExecutionJobNotFoundException.class,
            AssessmentNotFoundException.class,
            ReportNotFoundException.class,
            ReviewNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage(),
                OffsetDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(InvalidSubmissionException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(InvalidSubmissionException ex) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage(),
                OffsetDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
