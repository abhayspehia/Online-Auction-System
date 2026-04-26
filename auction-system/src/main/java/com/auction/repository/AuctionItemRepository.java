package com.auction.repository;

import com.auction.model.AuctionItem;
import com.auction.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuctionItemRepository extends JpaRepository<AuctionItem, Long> {

    List<AuctionItem> findByStatus(AuctionItem.AuctionStatus status);

    List<AuctionItem> findBySeller(User seller);

    @Query("SELECT a FROM AuctionItem a WHERE a.status = 'ACTIVE' AND a.endTime > :now ORDER BY a.endTime ASC")
    List<AuctionItem> findActiveAuctions(@Param("now") LocalDateTime now);

    @Query("SELECT a FROM AuctionItem a WHERE a.status = 'ACTIVE' AND a.endTime <= :now")
    List<AuctionItem> findExpiredAuctions(@Param("now") LocalDateTime now);

    @Query("SELECT a FROM AuctionItem a WHERE a.status = 'PENDING' AND a.startTime <= :now")
    List<AuctionItem> findAuctionsToStart(@Param("now") LocalDateTime now);

    @Query("SELECT a FROM AuctionItem a WHERE LOWER(a.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(a.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<AuctionItem> searchAuctions(@Param("query") String query);

    List<AuctionItem> findByCategory(String category);

    @Query("SELECT a FROM AuctionItem a ORDER BY a.bidCount DESC")
    List<AuctionItem> findAllOrderByBidCountDesc();
}
