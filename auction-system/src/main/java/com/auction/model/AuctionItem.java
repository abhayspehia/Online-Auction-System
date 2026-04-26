package com.auction.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "auction_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuctionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "starting_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal startingPrice;

    @Column(name = "current_price", precision = 15, scale = 2)
    private BigDecimal currentPrice;

    @Column(name = "reserve_price", precision = 15, scale = 2)
    private BigDecimal reservePrice;

    @Column(name = "buy_now_price", precision = 15, scale = 2)
    private BigDecimal buyNowPrice;

    @Column(name = "min_bid_increment", precision = 10, scale = 2)
    private BigDecimal minBidIncrement;

    @Enumerated(EnumType.STRING)
    private AuctionStatus status;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winning_bidder_id")
    private User winningBidder;

    @OneToMany(mappedBy = "auctionItem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("amount DESC")
    private List<Bid> bids;

    private String category;
    private String imageUrl;

    @Column(name = "bid_count")
    private int bidCount;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (currentPrice == null) {
            currentPrice = startingPrice;
        }
        if (status == null) {
            status = AuctionStatus.PENDING;
        }
        if (minBidIncrement == null) {
            minBidIncrement = new BigDecimal("1.00");
        }
        bidCount = 0;
    }

    public boolean isActive() {
        return status == AuctionStatus.ACTIVE &&
               LocalDateTime.now().isBefore(endTime) &&
               LocalDateTime.now().isAfter(startTime != null ? startTime : createdAt);
    }

    public enum AuctionStatus {
        PENDING, ACTIVE, ENDED, CANCELLED, SOLD
    }
}
