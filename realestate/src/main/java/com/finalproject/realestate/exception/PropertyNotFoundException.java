package com.finalproject.realestate.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** 找不到房產，或房產不屬於目前使用者；API 回傳 404。 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class PropertyNotFoundException extends RuntimeException {
    public PropertyNotFoundException(long id) {
        super("找不到房產" + id);
    }
}
