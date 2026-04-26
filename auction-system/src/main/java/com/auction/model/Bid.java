package com.auction.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bids")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "bid_time")
    private LocalDateTime bidTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bidder_id", nullable = false)
    private User bidder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auction_item_id", nullable = false)
    private AuctionItem auctionItem;

    @Enumerated(EnumType.STRING)
    private BidStatus status;

    @Column(name = "auto_bid_limit", precision = 15, scale = 2)
    private BigDecimal autoBidLimit; // for proxy/auto-bidding

    @PrePersist
    protected void onCreate() {
        bidTime = LocalDateTime.now();
        if (status == null) {
            status = BidStatus.ACTIVE;
        }
    }

    public enum BidStatus {
        ACTIVE, OUTBID, WON, CANCELLED
    }
}
