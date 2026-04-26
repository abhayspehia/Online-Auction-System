package com.auction.service;

import com.auction.model.*;
import com.auction.repository.*;
import com.auction.websocket.BidMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AuctionService {

    @Autowired
    private AuctionItemRepository auctionItemRepository;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    // ─── Auction Management ────────────────────────────────────────────────────

    @Transactional
    public AuctionItem createAuction(AuctionItem item, String sellerUsername) {
        User seller = userRepository.findByUsername(sellerUsername)
            .orElseThrow(() -> new RuntimeException("Seller not found"));
        item.setSeller(seller);
        item.setStatus(AuctionItem.AuctionStatus.ACTIVE); // start immediately for prototype
        item.setStartTime(LocalDateTime.now());
        return auctionItemRepository.save(item);
    }

    public List<AuctionItem> getActiveAuctions() {
        return auctionItemRepository.findActiveAuctions(LocalDateTime.now());
    }

    public List<AuctionItem> getAllAuctions() {
        return auctionItemRepository.findAll();
    }

    public Optional<AuctionItem> getAuctionById(Long id) {
        return auctionItemRepository.findById(id);
    }

    public List<AuctionItem> getAuctionsBySeller(String username) {
        User seller = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return auctionItemRepository.findBySeller(seller);
    }

    public List<AuctionItem> searchAuctions(String query) {
        return auctionItemRepository.searchAuctions(query);
    }

    // ─── Bidding ───────────────────────────────────────────────────────────────

    @Transactional
    public Bid placeBid(Long auctionId, BigDecimal amount, String bidderUsername) {
        AuctionItem auction = auctionItemRepository.findById(auctionId)
            .orElseThrow(() -> new RuntimeException("Auction not found"));

        User bidder = userRepository.findByUsername(bidderUsername)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Validations
        if (!auction.isActive()) {
            throw new RuntimeException("Auction is not active");
        }
        if (auction.getSeller().getUsername().equals(bidderUsername)) {
            throw new RuntimeException("Sellers cannot bid on their own items");
        }

        BigDecimal minimumBid = auction.getCurrentPrice().add(auction.getMinBidIncrement());
        if (amount.compareTo(minimumBid) < 0) {
            throw new RuntimeException("Bid must be at least " + minimumBid);
        }

        // Mark previous top bid as outbid
        bidRepository.findFirstByAuctionItemOrderByAmountDesc(auction).ifPresent(prevBid -> {
            prevBid.setStatus(Bid.BidStatus.OUTBID);
            bidRepository.save(prevBid);
        });

        // Create new bid
        Bid bid = Bid.builder()
            .amount(amount)
            .bidder(bidder)
            .auctionItem(auction)
            .status(Bid.BidStatus.ACTIVE)
            .build();
        Bid savedBid = bidRepository.save(bid);

        // Update auction current price and bid count
        auction.setCurrentPrice(amount);
        auction.setBidCount(auction.getBidCount() + 1);
        auction.setWinningBidder(bidder);
        auctionItemRepository.save(auction);

        // Broadcast bid update via WebSocket
        BidMessage message = BidMessage.builder()
            .auctionId(auctionId)
            .bidderUsername(bidderUsername)
            .amount(amount)
            .bidCount(auction.getBidCount())
            .timestamp(LocalDateTime.now().toString())
            .type("NEW_BID")
            .build();

        messagingTemplate.convertAndSend("/topic/auction/" + auctionId, message);

        // Check buy-now
        if (auction.getBuyNowPrice() != null && amount.compareTo(auction.getBuyNowPrice()) >= 0) {
            endAuction(auction, bidder, "BUY_NOW");
        }

        return savedBid;
    }

    @Transactional
    public void endAuction(AuctionItem auction, User winner, String reason) {
        auction.setStatus(AuctionItem.AuctionStatus.SOLD);
        auction.setWinningBidder(winner);
        auctionItemRepository.save(auction);

        BidMessage message = BidMessage.builder()
            .auctionId(auction.getId())
            .bidderUsername(winner != null ? winner.getUsername() : "none")
            .amount(auction.getCurrentPrice())
            .bidCount(auction.getBidCount())
            .timestamp(LocalDateTime.now().toString())
            .type("AUCTION_ENDED")
            .winnerUsername(winner != null ? winner.getUsername() : null)
            .build();

        messagingTemplate.convertAndSend("/topic/auction/" + auction.getId(), message);
        messagingTemplate.convertAndSend("/topic/auctions", message); // global feed
    }

    // ─── Scheduler: Auto-expire auctions ──────────────────────────────────────

    @Scheduled(fixedDelay = 5000) // every 5 seconds
    @Transactional
    public void checkExpiredAuctions() {
        List<AuctionItem> expired = auctionItemRepository.findExpiredAuctions(LocalDateTime.now());
        for (AuctionItem item : expired) {
            if (item.getWinningBidder() != null) {
                endAuction(item, item.getWinningBidder(), "TIME_ENDED");
            } else {
                item.setStatus(AuctionItem.AuctionStatus.ENDED);
                auctionItemRepository.save(item);

                BidMessage message = BidMessage.builder()
                    .auctionId(item.getId())
                    .amount(item.getCurrentPrice())
                    .bidCount(item.getBidCount())
                    .timestamp(LocalDateTime.now().toString())
                    .type("AUCTION_ENDED")
                    .build();
                messagingTemplate.convertAndSend("/topic/auction/" + item.getId(), message);
            }
        }
    }

    public List<Bid> getBidHistory(Long auctionId) {
        AuctionItem item = auctionItemRepository.findById(auctionId)
            .orElseThrow(() -> new RuntimeException("Auction not found"));
        return bidRepository.findByAuctionItemOrderByAmountDesc(item);
    }

    public List<Bid> getUserBids(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return bidRepository.findByBidderOrderByBidTimeDesc(user);
    }
}
