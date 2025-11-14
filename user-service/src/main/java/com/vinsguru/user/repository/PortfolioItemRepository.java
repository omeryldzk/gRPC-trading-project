package com.vinsguru.user.repository;

import com.vinsguru.common.Ticker;
import com.vinsguru.user.entity.PortfolioItem;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioItemRepository extends CrudRepository<PortfolioItem, Integer> {


    List<PortfolioItem> findByUserId(Integer userId);

    // Add new portfolio item for user and ticker
    Optional<PortfolioItem> findByUserIdAndTicker(Integer userId, Ticker ticker);

}
