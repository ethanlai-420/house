package com.finalproject.realestate.exception;

/** 帳戶餘額不足，無法扣款。 */
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException() {
        super("帳戶餘額不足");
    }
}
