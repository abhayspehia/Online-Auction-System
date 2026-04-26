package com.auction.websocket;

import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidMessage {
    private Long auctionId;
    private String bidderUsername;
    private BigDecimal amount;
    private int bidCount;
    private String timestamp;
    private String type; // NEW_BID, AUCTION_ENDED, AUCTION_STARTED, AUCTION_UPDATE
    private String winnerUsername;
    private String message;
}
