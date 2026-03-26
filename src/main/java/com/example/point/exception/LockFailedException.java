package com.example.point.exception;

/**
 * 락 획득 실패 예외
 */
public class LockFailedException extends RuntimeException {

    public LockFailedException(String message) {
        super(message);
    }
}