<div align="center">

# 🎬 Cineverse

**A premium, cross-platform 3D movie ticket booking app**

Pick your movie, rotate a 3D auditorium, choose your exact seat and walk in with a QR ticket.

![Status](https://img.shields.io/badge/status-in%20development-D4B483?style=flat-square)
![Java](https://img.shields.io/badge/Java-25-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-8-DC382D?style=flat-square&logo=redis&logoColor=white)

</div>

---

## Table of contents

- [About](#about)
- [Features](#features)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Data model](#data-model)
- [How double booking is prevented](#how-double-booking-is-prevented)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
- [API overview](#api-overview)
- [Roadmap](#roadmap)
- [Design](#design)
- [Author](#author)

## About

Cineverse is a movie ticket booking platform for Android and iOS built around an immersive 3D experience. Users browse movies, explore a realistic 3D cinema auditorium, select individual seats and pay securely. Tickets are issued as QR codes that theatre staff scan at the door.

The project has three parts:

| Part | Platform | Purpose |
| --- | --- | --- |
| Customer app | Android and iOS | Discover movies, pick seats in 3D, book and pay |
| Admin dashboard | Web | Manage movies, theatres, shows, pricing and bookings |
| Theatre staff portal | Web (mobile-first) | Scan QR tickets, validate bookings, prevent duplicate entry |

It is a portfolio project built to practise Java backend development and Kotlin Multiplatform mobile development on a real-world problem, including concurrency control and payment handling.

## Features

**Customer app**
- Registration, login (JWT) and profile management
- Movie discovery: browse, search, details and upcoming releases
- Theatre discovery: cinemas, screens and showtimes
- 3D movie cards with cinematic animations
- 3D seat selection: rotate the auditorium, inspect seats, see live availability
- Temporary seat reservation with a countdown timer
- Payments, verification and refunds
- QR-code digital tickets and booking history

**Admin dashboard**
- Manage movies, theatres, screens and seat layouts
- Schedule shows and set pricing
- View bookings, payments and refunds

**Theatre staff portal**
- Scan QR tickets with the phone camera
- Admit, or reject as already used, wrong show or invalid
- Today's shows with entry counts

## Tech stack

| Layer | Technology |
| --- | --- |
| Mobile | Kotlin Multiplatform, Compose Multiplatform, Kotlin Coroutines and Flow, Ktor Client |
| 3D | Google Filament, GLB/glTF models |
| Backend | Java 25, Spring Boot 4.2, Spring Security and JWT, Spring Data JPA/Hibernate, REST, WebSockets |
| Data | PostgreSQL (permanent data), Redis (seat holds and caching), Flyway migrations |
| Web portals | React, TypeScript, Vite |
| Infrastructure | Docker, Docker Compose, cloud deployment |

## Architecture

The backend is a **modular monolith**: one Spring Boot application split into modules that talk only through each other's service interfaces.

```mermaid
flowchart TB
    C["Customer app<br/>Android and iOS"]
    A["Admin dashboard<br/>Web"]
    S["Theatre staff portal<br/>Web"]
    subgraph B["Spring Boot backend (modular monolith)"]
        direction LR
        U[User] ~~~ M[Movie] ~~~ T[Theatre] ~~~ SC[Screen] ~~~ SH[Show]
        SE[Seat] ~~~ BK[Booking] ~~~ P[Payment] ~~~ N[Notification]
    end
    C --> B
    A --> B
    S --> B
    B --> DB[("PostgreSQL<br/>permanent data")]
    B --> R[("Redis<br/>seat holds, cache")]
    B --> X["External services<br/>payments, email, push"]
```

Backend modules: User, Movie, Theatre, Screen, Show, Seat, Booking, Payment and Notification. Each module is organised as `api` (controllers and DTOs), `service`, `domain` (entities) and `repository`.

The mobile app follows MVVM with one-way data flow: screen → ViewModel → use case → repository → Ktor or local storage.

```mermaid
flowchart LR
    SCR[Screen] -->|events| VM[ViewModel]
    VM -->|state| SCR
    VM --> UC[Use case]
    UC --> REPO[Repository]
    REPO --> K["Ktor Client"]
    REPO --> L[("Local storage")]
```

The 3D auditorium sits behind a shared `AuditoriumView` interface with a separate implementation for each platform, and a 2D seat map in shared code is the fallback.

```mermaid
flowchart TB
    UI[Seat selection screen] --> Q{"3D available?"}
    Q -->|Yes| V["AuditoriumView<br/>shared interface"]
    V --> AND[Android implementation]
    V --> IOS[iOS implementation]
    Q -->|No| MAP["2D seat map<br/>shared code"]
```

## Data model

The core tables, as defined in the Flyway migrations.

```mermaid
erDiagram
    THEATRES ||--o{ SCREENS : has
    SCREENS ||--o{ LAYOUTS : "versioned as"
    SCREENS ||--o{ SEATS : contains
    LAYOUTS ||--o{ LAYOUT_SEATS : positions
    SEATS ||--o{ LAYOUT_SEATS : "placed by"
    MOVIES ||--o{ MOVIE_VERSIONS : has
    MOVIE_VERSIONS ||--o{ SHOWS : "screened as"
    SCREENS ||--o{ SHOWS : hosts
    SHOWS ||--o{ SHOW_SEATS : "stocks"
    SEATS ||--o{ SHOW_SEATS : "sold as"
    SHOWS ||--o{ SHOW_PRICES : prices
    USERS ||--o{ BOOKINGS : makes
    SHOWS ||--o{ BOOKINGS : receives
    BOOKINGS ||--|{ BOOKING_SEATS : includes
    SHOW_SEATS ||--o{ BOOKING_SEATS : "chosen in"
    BOOKINGS ||--o{ PAYMENTS : "paid by"
    PAYMENTS ||--o{ REFUNDS : "refunded by"
    BOOKING_SEATS ||--o| TICKETS : issues
    TICKETS ||--o{ TICKET_SCANS : logs
```

## How double booking is prevented

### Holding seats (built)

```mermaid
sequenceDiagram
    actor C as Customer
    participant API as BookingController
    participant S as BookingService
    participant DB as PostgreSQL
    C->>API: POST /bookings (show, seats)
    API->>S: createBooking
    S->>DB: Lock selected show_seats rows
    alt Every seat is AVAILABLE
        S->>DB: Mark seats HELD for 5 minutes
        S->>DB: Save booking as PENDING_PAYMENT
        S-->>C: Booking, total and expiry time
    else Any seat is taken
        S-->>C: Reject, nothing is held
    end
```

### Seat lifecycle (built)

A background job runs every 30 seconds and releases expired holds.

```mermaid
stateDiagram-v2
    [*] --> AVAILABLE : show created
    AVAILABLE --> HELD : booking created
    HELD --> BOOKED : payment succeeds
    HELD --> AVAILABLE : hold expires
    BOOKED --> [*]
```

### Payment and confirmation (planned)

The backend currently uses a mock gateway in the `dev` profile. This is the target flow with Razorpay.

```mermaid
flowchart TB
    A[Customer starts payment] --> B[PaymentService]
    B --> L[Lock booking]
    L --> V{"Pending and hold valid?"}
    V -->|No| R[Reject payment initiation]
    V -->|Yes| O[Create Razorpay order]
    O --> SV[Save payment record]
    SV --> CD[Return checkout details]
    CD --> CO[Customer completes checkout]
    CO --> VS["Verify signature and payment status<br/>(signed webhook)"]
    VS --> CAP{"Payment captured?"}
    CAP -->|No| F[Keep pending or mark failed]
    CAP -->|Yes| FREE{"Seats still held or free?"}
    FREE -->|Yes| OK[Confirm booking and book seats]
    OK --> QR[Issue QR ticket and update seat map]
    FREE -->|No| RF[Refund payment]
```

### Target design

1. The user selects seats and Redis holds all of them **atomically** for a short time (8 minutes).
2. A pending booking and a payment order are created.
3. The backend verifies the payment gateway's signed webhook.
4. Seats are saved in PostgreSQL, protected by a partial unique index on `booking_seats (show_id, seat_id) WHERE active`.
5. A QR ticket is issued and the seat map is updated live over WebSocket.

If a hold expires, the seats return to sale. A late payment is confirmed only if the seats are still free and is refunded otherwise. Repeated webhooks never create a second booking or refund.

At the theatre door, duplicate entry is blocked in the same way, with one atomic update that succeeds only while `checked_in_at IS NULL`.

### Ticket check at the door (planned)

```mermaid
flowchart TB
    Q[Staff scans QR code] --> V{"Valid ticket for this show?"}
    V -->|No| X[Reject: invalid or wrong show]
    V -->|Yes| U{"Atomic check-in succeeds?"}
    U -->|Yes| OK[Admit]
    U -->|No| D[Reject: already used]
```

## Project structure

> Planned layout. Adjust to match the repository.

```text
cineverse/
├── backend/          Spring Boot application
├── mobile/           Kotlin Multiplatform app (shared, androidApp, iosApp)
├── web/              React app for the admin dashboard and staff portal
├── docs/             Architecture notes and screenshots
├── docker-compose.yml
└── README.md
```

## Getting started

### Prerequisites

- JDK 25
- Docker and Docker Compose
- Android Studio (for the mobile app)
- Xcode, on a Mac (for the iOS app)
- Node.js 24 LTS (for the web portals)

### Clone

```bash
git clone https://github.com/Arman-F-Mithagari/cineverse.git
cd cineverse
```

### Start the databases

```bash
docker compose up -d postgres redis
```

### Run the backend

```bash
cd backend
./gradlew bootRun
```

The API runs at `http://localhost:8080/api/v1`. Database migrations run on startup.

### Run the mobile app

Open `mobile/` in Android Studio, select the Android run configuration and set the API base URL in the app's configuration. For iOS, open `mobile/iosApp` in Xcode.

### Run the web portals

```bash
cd web
npm install
npm run dev
```

### Configuration

Copy `.env.example` to `.env` and set your own values. Never commit real secrets.

| Variable | Purpose |
| --- | --- |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | PostgreSQL connection |
| `REDIS_URL` | Redis connection |
| `JWT_SECRET` | Token signing key |
| `PAYMENT_KEY`, `PAYMENT_SECRET` | Payment gateway credentials |

## API overview

Base path: `/api/v1`

| Endpoint | Purpose |
| --- | --- |
| `POST /auth/register`, `/auth/login`, `/auth/refresh` | Accounts and tokens |
| `GET /movies`, `/movies/{id}` | Discovery and search |
| `GET /theatres`, `/movies/{id}/shows` | Cinemas and showtimes |
| `GET /shows/{id}/seats` | Seat layout and availability |
| `POST /shows/{id}/holds` | Hold seats temporarily |
| `POST /bookings`, `GET /bookings/{id}` | Create and view bookings |
| `POST /payments/webhook` | Signed gateway confirmation |
| `POST /bookings/{id}/cancel` | Cancel and refund |
| `GET /staff/shows`, `POST /staff/tickets/scan` | Staff portal |
| `/admin/**` | Admin management |
| `WebSocket /topic/shows/{id}/seats` | Live seat changes |

## Roadmap

- [ ] **Phase 1:** project setup, backend foundation, database and authentication
- [ ] **Phase 2:** movie discovery, theatres and showtimes
- [ ] **Phase 3:** seat management, temporary reservations and real-time updates
- [ ] **Phase 4:** 3D auditorium and interactive seat selection
- [ ] **Phase 5:** payments, booking confirmation and QR tickets
- [ ] **Phase 6:** admin dashboard, staff portal, testing and deployment

Later ideas: AI movie recommendations, loyalty programme and social features.

## Design

A premium cinematic look: deep black backgrounds, champagne-gold accents, burgundy highlights, dark charcoal cards, smooth animations and clean layouts.

| Colour | Hex |
| --- | --- |
| Background | `#0A0A0B` |
| Card | `#17171A` |
| Champagne gold | `#D4B483` |
| Burgundy | `#7A1F35` |
| Ivory text | `#F5F1E8` |

## Author

**Arman Mithagari**

- GitHub: [@Arman-F-Mithagari](https://github.com/Arman-F-Mithagari)
- LinkedIn: [Arman Mithagari](https://www.linkedin.com/in/arman-mithagari/)
