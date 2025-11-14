package com.vinsguru.aggregator.exceptions;

public class InsufficientStockException extends RuntimeException{
    public InsufficientStockException(String message){
        super(message);
    }

    public String getMessage(){
        return super.getMessage();
    }
}
