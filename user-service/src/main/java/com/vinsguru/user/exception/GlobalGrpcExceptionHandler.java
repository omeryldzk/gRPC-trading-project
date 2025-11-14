package com.vinsguru.user.exception;
import io.grpc.Status;

import net.devh.boot.grpc.server.advice.GrpcAdvice;
import net.devh.boot.grpc.server.advice.GrpcExceptionHandler;

@GrpcAdvice
public class GlobalGrpcExceptionHandler {

    @GrpcExceptionHandler(UserNotFoundException.class)
    public Status handleUserNotFound(UserNotFoundException ex){
        return Status.NOT_FOUND.withDescription(ex.getMessage());
    }

    @GrpcExceptionHandler(InsufficientStockException.class)
    public Status handleInsufficientStock(InsufficientStockException ex){
        return Status.FAILED_PRECONDITION.withDescription(ex.getMessage());
    }
}

