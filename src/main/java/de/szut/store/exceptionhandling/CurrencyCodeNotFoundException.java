package de.szut.store.exceptionhandling;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class CurrencyCodeNotFoundException extends RuntimeException{
    public CurrencyCodeNotFoundException(String message){
        super(message);
    }
}