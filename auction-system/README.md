# 🏛️ BidForge — Live Auction System

A complete real-time auction platform built with **Java 17 + Spring Boot 3.2 + WebSockets**.

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+

### Run the Application
```bash
cd auction-system
.\mvnw.cmd spring-boot:run
```

### Stop the Application
To stop (pause) the running application, press `Ctrl + C` in the terminal where it's running.

Then open: **http://localhost:8080**

---

## 👤 Demo Accounts

All accounts use password: `password`

| Username | Role   | Can Do                        |
|----------|--------|-------------------------------|
| seller1  | SELLER | List items, view bids         |
| seller2  | SELLER | List items, view bids         |
| buyer1   | BUYER  | Browse & bid on auctions      |
| buyer2   | BUYER  | Browse & bid on auctions      |
| buyer3   | BUYER  | Browse & bid on auctions      |
| admin    | ADMIN  | Full access                   |

---

## 🏗️ Architecture

```
src/main/java/com/auction/
├── AuctionApplication.java          # Spring Boot entry point
│
├── model/
│   ├── User.java                    # Users (BUYER / SELLER / ADMIN)
│   ├── AuctionItem.java             # Auction listings with full lifecycle
│   └── Bid.java                     # Individual bids with status tracking
│
├── repository/                       # Spring Data JPA repos
│   ├── UserRepository.java
│   ├── AuctionItemRepository.java   # Custom JPQL: search, expiry, active
│   └── BidRepository.java           # Top bid, bid history queries
│
├── service/
│   ├── AuctionService.java          # ★ Core: bid validation, WS broadcast, scheduler
│   ├── UserService.java             # Registration, BCrypt password
│   └── CustomUserDetailsService.java # Spring Security integration
│
├── controller/
│   ├── PageController.java          # Thymeleaf page routing (MVC)
│   ├── AuctionRestController.java   # REST API for auctions & bids
│   └── UserRestController.java      # REST API for registration
│
├── websocket/
│   ├── AuctionWebSocketController.java  # STOMP @MessageMapping handler
│   └── BidMessage.java              # WebSocket broadcast DTO
│
└── config/
    ├── WebSocketConfig.java         # STOMP broker + SockJS endpoint
    ├── SecurityConfig.java          # Role-based access rules
    └── DataSeeder.java              # Demo data (6 users, 8 auctions)
```

---

## ⚡ Real-Time Bidding Flow

```
[Browser] → SockJS connects to /ws
         → STOMP subscribes to /topic/auction/{id}

[User places bid]
         → STOMP sends to /app/bid/{id}
         → AuctionWebSocketController.handleBid()
         → AuctionService.placeBid()
              ├── Validates bid amount ≥ currentPrice + increment
              ├── Saves Bid entity to database
              ├── Updates AuctionItem.currentPrice
              └── SimpMessagingTemplate.convertAndSend("/topic/auction/{id}", BidMessage)

[All subscribers receive BidMessage JSON]
         → JavaScript updates: price, bid count, history list
         → Gold flash animation on price
         → Timer keeps counting down
```

---

## 🌐 Pages

| URL                  | Description                        | Access        |
|----------------------|------------------------------------|---------------|
| `/`                  | Homepage — live auction grid       | Public        |
| `/login`             | Login form                         | Public        |
| `/register`          | Registration (Buyer or Seller)     | Public        |
| `/auction/{id}`      | Auction detail + real-time bidding | Public/Auth   |
| `/dashboard`         | User dashboard (bids + listings)   | Authenticated |
| `/seller/create`     | Create new auction listing         | SELLER/ADMIN  |
| `/h2-console`        | H2 database console (prototype)    | Dev only      |

---

## 🔌 REST API

| Method | Endpoint                        | Description          |
|--------|---------------------------------|----------------------|
| GET    | `/api/auctions/public/all`      | All active auctions  |
| GET    | `/api/auctions/public/{id}`     | Single auction       |
| GET    | `/api/auctions/public/{id}/bids`| Bid history          |
| POST   | `/api/auctions/public/search`   | Search auctions      |
| POST   | `/api/auctions/{id}/bid`        | Place a bid (auth)   |
| POST   | `/api/auctions/create`          | Create listing       |
| GET    | `/api/auctions/my-listings`     | My listings (seller) |
| GET    | `/api/auctions/my-bids`         | My bid history       |
| POST   | `/api/users/register`           | Register new user    |

---

## 🔧 Key Features

- **Real-time bidding** — WebSocket (STOMP + SockJS) broadcasts to all viewers instantly
- **Auto-expiry scheduler** — `@Scheduled` task checks every 5 seconds for expired auctions
- **Bid validation** — Prevents self-bidding, enforces minimum increments
- **Buy Now** — Optional instant purchase price that ends the auction immediately
- **Reserve price** — Hidden minimum price for seller protection
- **Live countdown timers** — JavaScript updates every second, turns red under 5 minutes
- **Bid history** — Full audit trail with OUTBID status tracking
- **Role-based security** — Buyers can bid, Sellers can list, both protected by Spring Security
- **Search** — Full-text search across titles and descriptions

---

## 🔄 Auction Status Lifecycle

```
PENDING → ACTIVE → ENDED (no winner)
                 → SOLD  (with winner, via bid expiry or Buy Now)
                 → CANCELLED
```

---

## 📦 Production Upgrades

For production, replace:
- **H2** → PostgreSQL or MySQL
- **In-memory STOMP broker** → RabbitMQ or Redis pub/sub
- **H2 console** → Disable in production config
- Add **email notifications** (Spring Mail)
- Add **image upload** (AWS S3 / Cloudinary)
- Add **payment integration** (Stripe)
