package com.auction.repository;

import com.auction.model.AuctionItem;
import com.auction.model.Bid;
import com.auction.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BidRepository extends JpaRepository<Bid, Long> {

    List<Bid> findByAuctionItemOrderByAmountDesc(AuctionItem auctionItem);

    List<Bid> findByBidderOrderByBidTimeDesc(User bidder);

    @Query("SELECT b FROM Bid b WHERE b.auctionItem = :item ORDER BY b.amount DESC")
    List<Bid> findTopBidsByItem(@Param("item") AuctionItem item);

    @Query("SELECT b FROM Bid b WHERE b.auctionItem = :item AND b.status = 'ACTIVE' ORDER BY b.amount DESC")
    List<Bid> findActiveBidsByItem(@Param("item") AuctionItem item);

    Optional<Bid> findFirstByAuctionItemOrderByAmountDesc(AuctionItem item);

    @Query("SELECT COUNT(b) FROM Bid b WHERE b.auctionItem = :item")
    long countBidsByItem(@Param("item") AuctionItem item);

    @Query("SELECT b FROM Bid b WHERE b.bidder = :bidder AND b.auctionItem = :item ORDER BY b.amount DESC")
    List<Bid> findByBidderAndItem(@Param("bidder") User bidder, @Param("item") AuctionItem item);
}
