package com.finalproject.realestate.exception;

/** 找不到帳戶，或帳戶不屬於目前使用者。 */
public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(long id) {
        super("找不到帳戶 " + id);
    }
}
