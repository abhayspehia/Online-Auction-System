package com.auction.controller;

import com.auction.model.AuctionItem;
import com.auction.model.Bid;
import com.auction.service.AuctionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auctions")
public class AuctionRestController {

    @Autowired
    private AuctionService auctionService;

    @GetMapping("/public/all")
    public ResponseEntity<List<AuctionItem>> getAllActive() {
        return ResponseEntity.ok(auctionService.getActiveAuctions());
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<AuctionItem> getById(@PathVariable Long id) {
        return auctionService.getAuctionById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/public/{id}/bids")
    public ResponseEntity<List<Bid>> getBidHistory(@PathVariable Long id) {
        return ResponseEntity.ok(auctionService.getBidHistory(id));
    }

    @PostMapping("/public/search")
    public ResponseEntity<List<AuctionItem>> search(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(auctionService.searchAuctions(body.get("query")));
    }

    @PostMapping("/{id}/bid")
    public ResponseEntity<?> placeBid(@PathVariable Long id,
                                      @RequestBody Map<String, String> body,
                                      Principal principal) {
        try {
            BigDecimal amount = new BigDecimal(body.get("amount"));
            Bid bid = auctionService.placeBid(id, amount, principal.getName());
            return ResponseEntity.ok(Map.of(
                "success", true,
                "bidId", bid.getId(),
                "amount", bid.getAmount()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> createAuction(@RequestBody AuctionItem item, Principal principal) {
        try {
            AuctionItem saved = auctionService.createAuction(item, principal.getName());
            return ResponseEntity.ok(Map.of("success", true, "id", saved.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    @GetMapping("/my-listings")
    public ResponseEntity<List<AuctionItem>> myListings(Principal principal) {
        return ResponseEntity.ok(auctionService.getAuctionsBySeller(principal.getName()));
    }

    @GetMapping("/my-bids")
    public ResponseEntity<List<Bid>> myBids(Principal principal) {
        return ResponseEntity.ok(auctionService.getUserBids(principal.getName()));
    }
}
