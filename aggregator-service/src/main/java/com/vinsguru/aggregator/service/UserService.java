package com.vinsguru.aggregator.service;

import com.google.common.util.concurrent.ListenableFuture;
import com.vinsguru.aggregator.exceptions.UserNotFoundException;
import com.vinsguru.stock.StockServiceGrpc;
import com.vinsguru.user.UserInformation;
import com.vinsguru.user.UserInformationRequest;
import com.vinsguru.user.UserServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class UserService {

    @GrpcClient("stock-service")
    private StockServiceGrpc.StockServiceStub stockServiceStub;

    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStub;


    public UserInformation getUserInformation(int userId) {
        var request = UserInformationRequest.newBuilder()
                .setUserId(userId)
                .build();
        return this.userServiceBlockingStub.getUserInformation(request);
    }
}
