package com.shikshaSwap.Shiksha.Swap.identity.exception;

// Throw 400 when OTP is wrong or expired
public class InvalidOtpException extends RuntimeException {
    public InvalidOtpException(String message) { super(message); }
}