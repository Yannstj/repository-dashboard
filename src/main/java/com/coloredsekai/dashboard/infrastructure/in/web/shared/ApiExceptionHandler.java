package com.coloredsekai.dashboard.infrastructure.in.web.shared;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.coloredsekai.dashboard.application.exception.HabitArchivedException;
import com.coloredsekai.dashboard.application.exception.PositionAlreadyTakenException;
import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;

@RestControllerAdvice
class ApiExceptionHandler {

    // A rejected domain rule (e.g. empty name) becomes a 400 error on the client side
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleDomainRuleViolation(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(PositionAlreadyTakenException.class)
    ProblemDetail handlePositionAlreadyTaken(PositionAlreadyTakenException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(HabitArchivedException.class)
    ProblemDetail handleHabitArchived(HabitArchivedException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ProblemDetail handleUploadTooLarge(MaxUploadSizeExceededException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.PAYLOAD_TOO_LARGE, "Image must not exceed 5 MB");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ProblemDetail handleResourceNotFound(ResourceNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
