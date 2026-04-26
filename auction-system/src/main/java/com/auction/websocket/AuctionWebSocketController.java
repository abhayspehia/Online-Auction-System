package com.auction.websocket;

import com.auction.service.AuctionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.stereotype.Controller;
import java.math.BigDecimal;
import java.security.Principal;

@Controller
public class AuctionWebSocketController {

    @Autowired
    private AuctionService auctionService;

    @MessageMapping("/bid/{auctionId}")
    public void handleBid(@DestinationVariable Long auctionId,
                          @Payload BidRequest bidRequest,
                          Principal principal) {
        try {
            String username = principal.getName();
            auctionService.placeBid(auctionId, new BigDecimal(bidRequest.getAmount()), username);
        } catch (Exception e) {
            System.err.println("WebSocket bid error: " + e.getMessage());
        }
    }

    public static class BidRequest {
        private String amount;
        public String getAmount() { return amount; }
        public void setAmount(String amount) { this.amount = amount; }
    }
}
