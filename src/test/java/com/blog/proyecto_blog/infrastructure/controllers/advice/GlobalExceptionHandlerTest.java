package com.blog.proyecto_blog.infrastructure.controllers.advice;

import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler =
    new GlobalExceptionHandler();

    @Test
    void shouldReturnConflictWhenOptimisticLockingFails() {
        //Arrange
        OptimisticLockingFailureException exception =
                new OptimisticLockingFailureException(
                        "La versión del recurso ya no coincide"
                );

        //Act
        ResponseEntity<ProblemDetail> response =
                exceptionHandler.handleOptimisticLocking(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle())
                .isEqualTo("Conflicto de actualización");
        assertThat(response.getBody().getDetail())
                .isEqualTo(
                        "El recurso fue modificado por otra operación. "
                        + "Actualiza la información e inténtalo nuevamente"
                );
    }
}
