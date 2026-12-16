package dev.dedycker.review.projects.internal;

import dev.dedycker.review.projects.ProjectNotFoundException;
import dev.dedycker.review.projects.UnsupportedDesignTypeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ProjectsExceptionHandler {

    @ExceptionHandler(ProjectNotFoundException.class)
    ProblemDetail handleProjectNotFound(ProjectNotFoundException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(UnsupportedDesignTypeException.class)
    ProblemDetail handleUnsupportedDesignType(UnsupportedDesignTypeException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ex.getMessage());
    }


}
