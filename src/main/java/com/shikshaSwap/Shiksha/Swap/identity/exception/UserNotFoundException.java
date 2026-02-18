package com.shikshaSwap.Shiksha.Swap.identity.exception;

// Throw 404 when email isn't in DB
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) { super(message); }
}