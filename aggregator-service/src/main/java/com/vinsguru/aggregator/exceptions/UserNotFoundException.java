package com.vinsguru.aggregator.exceptions;

public class UserNotFoundException extends RuntimeException{
    public UserNotFoundException(String message){
        super(message);
    }

    public String getMessage(){
        return super.getMessage();
    }
}
