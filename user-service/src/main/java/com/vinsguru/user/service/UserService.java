package com.vinsguru.user.service;

import com.vinsguru.user.*;
import com.vinsguru.user.entity.PortfolioItem;
import com.vinsguru.user.repository.PortfolioItemRepository;
import com.vinsguru.user.repository.UserRepository;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;

@GrpcService
public class UserService extends UserServiceGrpc.UserServiceImplBase {

    public PortfolioItemRepository portfolioItemRepository;
    public UserRepository userRepository;

    public UserService(PortfolioItemRepository portfolioItemRepository, UserRepository userRepository) {
        this.portfolioItemRepository = portfolioItemRepository;
        this.userRepository = userRepository;
    }


    @Override
    public void getUserInformation(UserInformationRequest request, StreamObserver<UserInformation> responseObserver) {
        List<PortfolioItem> userItems = portfolioItemRepository.findByUserId(request.getUserId());
        var user = userRepository.findById(request.getUserId()).orElseThrow();
        UserInformation.Builder builder = UserInformation.newBuilder()
                .setUserId(user.getId())
                .setName(user.getName())
                .addAllHoldings(userItems.stream().map(item ->
                        Holding.newBuilder()
                                .setTicker(item.getTicker())
                                .setQuantity(item.getQuantity())
                                .build()
                ).toList());
        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void tradeStock(StockTradeRequest request, StreamObserver<StockTradeResponse> responseObserver) {
    // Find the ticker
    var portfolioItemOpt = portfolioItemRepository.findByUserIdAndTicker(
            request.getUserId(),
            request.getTicker()
    );
    StockTradeResponse response = StockTradeResponse.newBuilder().build();

    var user = userRepository.findById(request.getUserId()).orElseThrow();

    // Buy Action
    if(TradeAction.BUY.equals(request.getAction())){
        // If user has enough money
        Integer totalPrice = request.getQuantity() * request.getPrice();
        if (user.getBalance() >= totalPrice){
            // Deduct Balance
            user.setBalance(user.getBalance() - totalPrice);
            userRepository.save(user);

            PortfolioItem portfolioItem = portfolioItemOpt.orElseGet(() -> {
                PortfolioItem newItem = new PortfolioItem();
                newItem.setUserId(request.getUserId());
                newItem.setTicker(request.getTicker());
                newItem.setQuantity(0);
                return newItem;
            });

            // Update or create portfolio item
            portfolioItem.setQuantity(portfolioItem.getQuantity() + request.getQuantity());
            portfolioItemRepository.save(portfolioItem);

            response = StockTradeResponse.newBuilder()
                    .setUserId(request.getUserId())
                    .setTicker(request.getTicker())
                    .setQuantity(request.getQuantity())
                    .setAction(TradeAction.BUY)
                    .setBalance(user.getBalance())
                    .build();
        }
        else {
            response = StockTradeResponse.newBuilder()
                    .setUserId(request.getUserId())
                    .setTicker(request.getTicker())
                    .setQuantity(0)
                    .setAction(TradeAction.BUY)
                    .setBalance(user.getBalance())
                    .build();
        }
    }

    if(TradeAction.SELL.equals(request.getAction())){
        // If user has enough stock to sell
        if(portfolioItemOpt.isPresent() && portfolioItemOpt.get().getQuantity() >= request.getQuantity()){
            PortfolioItem portfolioItem = portfolioItemOpt.get();
            // Update portfolio item
            portfolioItem.setQuantity(portfolioItem.getQuantity() - request.getQuantity());
            portfolioItemRepository.save(portfolioItem);

            // Add Balance
            Integer totalPrice = request.getQuantity() * request.getPrice();
            user.setBalance(user.getBalance() + totalPrice);
            userRepository.save(user);

            response = StockTradeResponse.newBuilder()
                    .setUserId(request.getUserId())
                    .setTicker(request.getTicker())
                    .setQuantity(request.getQuantity())
                    .setAction(TradeAction.SELL)
                    .setBalance(user.getBalance())
                    .build();
            }
        else {
            response = StockTradeResponse.newBuilder()
                    .setUserId(request.getUserId())
                    .setTicker(request.getTicker())
                    .setQuantity(0)
                    .setAction(TradeAction.SELL)
                    .setBalance(user.getBalance())
                    .build();
        }

        }
    responseObserver.onNext(response);
    responseObserver.onCompleted();
    }
}