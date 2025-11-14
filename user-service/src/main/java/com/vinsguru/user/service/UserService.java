package com.vinsguru.user.service;

import com.vinsguru.user.*;
import com.vinsguru.user.entity.PortfolioItem;
import com.vinsguru.user.entity.User;
import com.vinsguru.user.exception.InsufficientStockException;
import com.vinsguru.user.exception.UserNotFoundException;
import com.vinsguru.user.repository.PortfolioItemRepository;
import com.vinsguru.user.repository.UserRepository;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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
        var user = userRepository.findById(request.getUserId()).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + request.getUserId())
        );

        List<PortfolioItem> userItems = portfolioItemRepository.findByUserId(request.getUserId());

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

        // Validate user exists
        var user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + request.getUserId()));

        // Fetch portfolio item of this stock
        var portfolioItemOpt = portfolioItemRepository.findByUserIdAndTicker(
                request.getUserId(),
                request.getTicker()
        );

        StockTradeResponse response;

        if (TradeAction.BUY.equals(request.getAction())) {
            response = buyStock(request, user, portfolioItemOpt);
        } else if (TradeAction.SELL.equals(request.getAction())) {
            response = sellStock(request, user, portfolioItemOpt);
        } else {
            throw new IllegalArgumentException("Unknown trade action: " + request.getAction());
        }

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Transactional
    public StockTradeResponse buyStock(StockTradeRequest request, User user,
                                       Optional<PortfolioItem> portfolioItemOpt) {

        int totalPrice = request.getQuantity() * request.getPrice();

        if (user.getBalance() < totalPrice) {
            throw new InsufficientStockException(
                    "Insufficient balance for user id: " + request.getUserId() +
                            " to buy " + request.getQuantity() + " of " + request.getTicker() +
                            " at price " + request.getPrice() + " | balance: " + user.getBalance()
            );
        }

        // Deduct balance
        user.setBalance(user.getBalance() - totalPrice);
        userRepository.save(user);

        // Create new record or update existing
        PortfolioItem item = portfolioItemOpt.orElseGet(() -> {
            PortfolioItem newItem = new PortfolioItem();
            newItem.setUserId(request.getUserId());
            newItem.setTicker(request.getTicker());
            newItem.setQuantity(0);
            return newItem;
        });

        item.setQuantity(item.getQuantity() + request.getQuantity());
        portfolioItemRepository.save(item);

        return StockTradeResponse.newBuilder()
                .setUserId(request.getUserId())
                .setTicker(request.getTicker())
                .setQuantity(request.getQuantity())
                .setAction(TradeAction.BUY)
                .setBalance(user.getBalance())
                .build();
    }

    @Transactional
    public StockTradeResponse sellStock(StockTradeRequest request, User user,
                                         Optional<PortfolioItem> portfolioItemOpt) {

        if (portfolioItemOpt.isEmpty() ||
                portfolioItemOpt.get().getQuantity() < request.getQuantity()) {

            throw new InsufficientStockException(
                    "Insufficient stocks for user id: " + request.getUserId() +
                            " to sell " + request.getQuantity() + " of " + request.getTicker()
            );
        }

        PortfolioItem item = portfolioItemOpt.get();

        // Deduct stocks
        item.setQuantity(item.getQuantity() - request.getQuantity());
        portfolioItemRepository.save(item);

        // Increase balance
        int totalPrice = request.getQuantity() * request.getPrice();
        user.setBalance(user.getBalance() + totalPrice);
        userRepository.save(user);

        return StockTradeResponse.newBuilder()
                .setUserId(request.getUserId())
                .setTicker(request.getTicker())
                .setQuantity(request.getQuantity())
                .setAction(TradeAction.SELL)
                .setBalance(user.getBalance())
                .build();
    }

}

