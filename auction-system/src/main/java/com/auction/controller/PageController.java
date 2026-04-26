package com.auction.controller;

import com.auction.model.AuctionItem;
import com.auction.model.User;
import com.auction.service.AuctionService;
import com.auction.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class PageController {

    @Autowired
    private AuctionService auctionService;

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home(Model model) {
        List<AuctionItem> auctions = auctionService.getActiveAuctions();
        model.addAttribute("auctions", auctions);
        model.addAttribute("allAuctions", auctionService.getAllAuctions());
        return "index";
    }

    // NEW: Marketplace page specifically for logged-in buyers
    @GetMapping("/marketplace")
    public String marketplace(Model model, Authentication auth) {
        if (auth != null) {
            model.addAttribute("currentUser", auth.getName());
        }
        List<AuctionItem> auctions = auctionService.getActiveAuctions();
        model.addAttribute("auctions", auctions);
        return "marketplace";
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        if (error != null) model.addAttribute("error", "Invalid username or password.");
        if (logout != null) model.addAttribute("message", "You have been logged out.");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@RequestParam String username,
                                 @RequestParam String email,
                                 @RequestParam String password,
                                 @RequestParam String role,
                                 RedirectAttributes redirectAttributes) {
        try {
            User.Role userRole = User.Role.valueOf(role.toUpperCase());
            userService.register(username, email, password, userRole);
            redirectAttributes.addFlashAttribute("success", "Account created! Please log in.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        String username = auth.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("user", user);

        if (user.getRole() == User.Role.SELLER || user.getRole() == User.Role.ADMIN) {
            model.addAttribute("myListings", auctionService.getAuctionsBySeller(username));
        }
        model.addAttribute("myBids", auctionService.getUserBids(username));
        model.addAttribute("activeAuctions", auctionService.getActiveAuctions());
        return "dashboard";
    }

    @GetMapping("/auction/{id}")
    public String auctionDetail(@PathVariable Long id, Model model, Authentication auth) {
        AuctionItem auction = auctionService.getAuctionById(id)
                .orElseThrow(() -> new RuntimeException("Auction not found"));
        model.addAttribute("auction", auction);
        model.addAttribute("bidHistory", auctionService.getBidHistory(id));
        if (auth != null) {
            model.addAttribute("currentUser", auth.getName());
            model.addAttribute("isSeller",
                    auction.getSeller().getUsername().equals(auth.getName()));
        }
        return "auction-detail";
    }

    @GetMapping("/seller/create")
    public String createAuctionPage(Model model) {
        model.addAttribute("item", new AuctionItem());
        return "create-auction";
    }

    @PostMapping("/seller/create")
    public String createAuctionSubmit(@RequestParam String title,
                                      @RequestParam String description,
                                      @RequestParam BigDecimal startingPrice,
                                      @RequestParam(required = false) BigDecimal reservePrice,
                                      @RequestParam(required = false) BigDecimal buyNowPrice,
                                      @RequestParam BigDecimal minBidIncrement,
                                      @RequestParam String category,
                                      @RequestParam(required = false) String imageUrl,
                                      @RequestParam int durationMinutes,
                                      Authentication auth,
                                      RedirectAttributes redirectAttributes) {
        try {
            AuctionItem item = new AuctionItem();
            item.setTitle(title);
            item.setDescription(description);
            item.setStartingPrice(startingPrice);
            item.setCurrentPrice(startingPrice);
            item.setReservePrice(reservePrice);
            item.setBuyNowPrice(buyNowPrice);
            item.setMinBidIncrement(minBidIncrement != null ? minBidIncrement : new BigDecimal("1.00"));
            item.setCategory(category);
            item.setImageUrl(imageUrl != null && !imageUrl.isEmpty() ? imageUrl :
                    "https://via.placeholder.com/400x300?text=" + title.replace(" ", "+"));
            item.setEndTime(LocalDateTime.now().plusMinutes(durationMinutes));

            AuctionItem saved = auctionService.createAuction(item, auth.getName());
            redirectAttributes.addFlashAttribute("success", "Auction created successfully!");
            return "redirect:/auction/" + saved.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/seller/create";
        }
    }
}