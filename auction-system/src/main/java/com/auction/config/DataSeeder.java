package com.auction.config;

import com.auction.model.AuctionItem;
import com.auction.model.User;
import com.auction.service.AuctionService;
import com.auction.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private AuctionService auctionService;

    @Override
    public void run(String... args) throws Exception {
        // Create users
        userService.register("seller1", "seller1@auction.com", "password", User.Role.SELLER);
        userService.register("seller2", "seller2@auction.com", "password", User.Role.SELLER);
        userService.register("buyer1",  "buyer1@auction.com",  "password", User.Role.BUYER);
        userService.register("buyer2",  "buyer2@auction.com",  "password", User.Role.BUYER);
        userService.register("buyer3",  "buyer3@auction.com",  "password", User.Role.BUYER);
        userService.register("admin",   "admin@auction.com",   "password", User.Role.ADMIN);

        // Demo auctions
        createAuction("seller1", "Vintage Rolex Submariner 1969",
            "Rare original Rolex Submariner with box and papers. Dial is pristine, crystal has minor scratches.",
            "Electronics", "https://images.unsplash.com/photo-1587836374828-4dbafa94cf0e?w=500",
            new BigDecimal("4500.00"), null, new BigDecimal("12000.00"), new BigDecimal("100.00"), 30);

        createAuction("seller1", "Apple MacBook Pro M3 Max - Sealed",
            "Brand new sealed MacBook Pro 16-inch with M3 Max chip, 48GB RAM, 1TB SSD. Space Black.",
            "Electronics", "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=500",
            new BigDecimal("2800.00"), new BigDecimal("3200.00"), new BigDecimal("3800.00"), new BigDecimal("50.00"), 45);

        createAuction("seller2", "1967 Ford Mustang Fastback",
            "Numbers matching 1967 Mustang Fastback, 390 FE V8, 4-speed manual. Highland Green, recently restored.",
            "Vehicles", "https://images.unsplash.com/photo-1544636331-e26879cd4d9b?w=500",
            new BigDecimal("35000.00"), new BigDecimal("42000.00"), null, new BigDecimal("500.00"), 60);

        createAuction("seller2", "Original Banksy Signed Print - Balloon Girl",
            "Authenticated Banksy limited edition print. COA included, framed museum quality. #47/150.",
            "Art", "https://images.unsplash.com/photo-1579783902614-a3fb3927b6a5?w=500",
            new BigDecimal("8000.00"), null, new BigDecimal("20000.00"), new BigDecimal("200.00"), 90);

        createAuction("seller1", "Sony PlayStation 5 Console Bundle",
            "PS5 disc edition with 2 controllers, 5 games including Spider-Man 2 and God of War Ragnarok.",
            "Gaming", "https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=500",
            new BigDecimal("450.00"), null, new BigDecimal("750.00"), new BigDecimal("10.00"), 20);

        createAuction("seller2", "Rare First Edition - Harry Potter",
            "First edition, first printing of Harry Potter and the Philosopher's Stone. Very good condition.",
            "Books", "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=500",
            new BigDecimal("15000.00"), new BigDecimal("20000.00"), null, new BigDecimal("250.00"), 120);

        createAuction("seller1", "Leica M10-R Rangefinder Camera",
            "Like-new Leica M10-R black chrome, 40MP sensor. Includes 50mm f/2 Summicron APO lens.",
            "Photography", "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=500",
            new BigDecimal("7500.00"), null, new BigDecimal("11000.00"), new BigDecimal("100.00"), 40);

        createAuction("seller2", "Herman Miller Aeron Chair - Size C",
            "Aeron fully loaded with all adjustments. PostureFit SL, fully adjustable arms. Barely used.",
            "Furniture", "https://images.unsplash.com/photo-1580480055273-228ff5388ef8?w=500",
            new BigDecimal("800.00"), null, new BigDecimal("1500.00"), new BigDecimal("25.00"), 25);

        System.out.println("✅ Demo data seeded successfully!");
        System.out.println("👤 Users: seller1, seller2, buyer1, buyer2, buyer3, admin (all password: 'password')");
        System.out.println("🏷️  8 demo auctions created and active");
    }

    private void createAuction(String sellerUsername, String title, String description,
                                 String category, String imageUrl,
                                 BigDecimal startPrice, BigDecimal reservePrice,
                                 BigDecimal buyNowPrice, BigDecimal minIncrement,
                                 int durationMinutes) {
        AuctionItem item = new AuctionItem();
        item.setTitle(title);
        item.setDescription(description);
        item.setCategory(category);
        item.setImageUrl(imageUrl);
        item.setStartingPrice(startPrice);
        item.setCurrentPrice(startPrice);
        item.setReservePrice(reservePrice);
        item.setBuyNowPrice(buyNowPrice);
        item.setMinBidIncrement(minIncrement);
        item.setEndTime(LocalDateTime.now().plusMinutes(durationMinutes));
        auctionService.createAuction(item, sellerUsername);
    }
}
