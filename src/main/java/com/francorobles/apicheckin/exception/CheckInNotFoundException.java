package com.francorobles.apicheckin.exception;

public class CheckInNotFoundException extends RuntimeException {
    public CheckInNotFoundException(Long id) {
        super("No se encontró el check-in con ID: " + id);
    }
}