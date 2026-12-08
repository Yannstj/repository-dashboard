package com.coloredsekai.dashboard.infrastructure.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.coloredsekai.dashboard.application.exception.HabitNotFoundException;

@RestControllerAdvice
class ApiExceptionHandler {

    // Une règle du domaine refusée (ex. nom vide) devient une erreur 400 côté client
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleDomainRuleViolation(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(HabitNotFoundException.class)
    ProblemDetail handleHabitNotFound(HabitNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
