package com.blog.proyecto_blog.domain.exceptions;

public class InvalidSortPropertyException extends RuntimeException {

    public InvalidSortPropertyException(String property) {
        super("No está permitido ordenar por el campo: " + property);
    }
}
