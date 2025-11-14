package com.vinsguru.aggregator.service;

import com.vinsguru.user.StockTradeRequest;
import com.vinsguru.user.StockTradeResponse;
import com.vinsguru.user.UserServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;



@Service
public class TradeService {
    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStub;

    public StockTradeResponse tradeStock(StockTradeRequest request) {
        return this.userServiceBlockingStub.tradeStock(request);
    }







}
