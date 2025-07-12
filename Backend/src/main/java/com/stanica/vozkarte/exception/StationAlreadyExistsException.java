package com.stanica.vozkarte.exception;

public class StationAlreadyExistsException extends RuntimeException {
    public StationAlreadyExistsException(String message) {
        super(message);
    }
}