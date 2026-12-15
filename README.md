# TetraXchange — AI-Powered Second-Hand Marketplace

**Buy. Sell. Trade. Bid. Connect.**

An intelligent, microservices-based marketplace designed to make second-hand commerce more accessible, efficient, interactive and trustworthy.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.0.2-6DB33F)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2022.0.0-6DB33F)
![Vue.js](https://img.shields.io/badge/Vue.js-3-42B883)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1)
![Redis](https://img.shields.io/badge/Redis-DC382D)
![Nacos](https://img.shields.io/badge/Nacos-Service%20Discovery-blue)
![Microservices](https://img.shields.io/badge/Microservices-14-purple)
![Netlify](https://img.shields.io/badge/Netlify-Deployment-00C7B7)
![Status](https://img.shields.io/badge/Status-Active%20Development-brightgreen)

**Live Demonstration:** [tetraxchange.netlify.app](https://tetraxchange.netlify.app)

**Development Team:** Team Tetraverse

**Course:** Architecture-Based Software Development

**Institution:** China University of Petroleum (East China)

---

## Table of Contents

- Project Overview
- Project Objectives
- Key Features
- User Roles
- System Architecture
- Microservices
- Technology Stack
- Business Workflows
- Artificial Intelligence
- Security Architecture
- Repository Structure
- Installation and Configuration
- Running the Application
- API Architecture
- Deployment
- Testing and Verification
- Development Workflow
- Current Limitations
- Future Enhancements
- Development Team

---

## 1. Project Overview

TetraXchange is an AI-powered second-hand goods marketplace developed using a distributed microservices architecture. It provides an integrated platform where users can purchase, sell, exchange and bid on pre-owned products while communicating directly with other marketplace participants.

Unlike conventional second-hand marketplaces that primarily focus on product listings and transactions, TetraXchange combines traditional e-commerce functionality with artificial intelligence, product exchange, scheduled auctions, real-time communication, community moderation and centralized administration.

The platform is designed around modular business services, allowing individual components to be developed, maintained and extended independently.

TetraXchange promotes sustainable consumption by encouraging the reuse and exchange of existing products, reducing unnecessary waste and extending product lifecycles.

The platform currently operates using a **Cash on Delivery (COD)** transaction model. Online payment processing is intentionally excluded from the current system scope.

## 2. Project Objectives

- Develop a comprehensive second-hand marketplace using microservices architecture.
- Apply distributed software development principles to a practical business system.
- Enable independent development and maintenance of business services.
- Integrate artificial intelligence into marketplace operations.
- Support purchasing, selling, product exchange and competitive bidding.
- Provide secure communication between buyers and sellers.
- Establish a trustworthy marketplace through reviews, reporting and moderation.
- Provide centralized administrative management and system monitoring.
- Implement a responsive, bilingual and user-friendly frontend.
- Demonstrate service discovery, API routing, load balancing and inter-service communication.

## 3. Key Features

### 3.1 Marketplace

- Product creation, editing and management.
- Product images and media uploads.
- Product catalog and detailed product information.
- Category-based browsing.
- Keyword-based product search.
- Product filtering and sorting.
- Product availability and inventory management.
- Seller profiles and listings.
- AI-assisted product discovery.

### 3.2 Account and Profile Management

- User registration and authentication.
- JWT-based session authentication.
- Buyer, seller and administrator roles.
- Personal profile management.
- Delivery address management.
- Account security settings.
- Language and appearance preferences.

### 3.3 Order Management

- Product purchasing through Cash on Delivery.
- Delivery address selection.
- Order creation and order history.
- Order status management.
- Buyer and seller order interfaces.
- Order cancellation according to applicable business rules.
- Administrative order oversight.
- Auction winner checkout.

### 3.4 Product Trading

- Product-for-product exchange.
- Trading request creation.
- Incoming and outgoing trade management.
- Trade acceptance and rejection.
- Trade completion.
- Trading history.
- AI-assisted trade matching.

### 3.5 Live Auctions

- Scheduled daily auctions.
- Selection of eligible marketplace products.
- Auction participation and entry management.
- Real-time competitive bidding.
- Live auction status updates.
- Auction history.
- Winner determination.
- Cash on Delivery checkout for auction winners.
- Administrative auction management.

### 3.6 Buyer–Seller Communication

- Product-related private conversations.
- Real-time text messaging using WebSocket and STOMP.
- Conversation history.
- Message acknowledgements.
- Read receipts.
- Unread message tracking.
- Connection recovery and history retrieval.

### 3.7 Notifications

- In-app notification center.
- Notification bell with unread counter.
- Automatic notification polling.
- Notification popups.
- Individual and bulk read operations.
- Notification deletion.
- Administrative announcements.
- Notification support for marketplace activity.

### 3.8 Reviews and Community Trust

- Marketplace review management.
- User feedback and reputation-related functionality.
- AI-assisted review summarization.
- Product reporting.
- User reporting.
- Report status management.
- Administrative moderation and decision history.

### 3.9 Administration

A dedicated administrator interface provides centralized management of marketplace operations.

Administrative modules include:

- Dashboard and marketplace statistics.
- User management.
- Product management.
- Order management.
- Auction management.
- Moderation and report handling.
- Dispute management.
- System announcements.
- Audit logs.
- Service integration status.
- System settings.

### 3.10 User Interface

- Responsive Vue.js single-page application.
- Green-and-cream light theme.
- Dark appearance mode.
- English and Chinese language support.
- Dedicated buyer, seller and administrator interfaces.
- Reusable frontend components.
- Responsive dialogs, forms and navigation.
- Integrated AI Studio.

## 4. User Roles

| Capability | Buyer | Seller | Administrator |
|---|---|---|---|
| Browse and search products | Yes | Yes | According to access policy |
| Manage personal profile | Yes | Yes | Yes |
| Purchase products | Yes | According to business rules | — |
| Manage product listings | — | Yes | Oversight |
| Participate in trading | Supported | Supported | Oversight |
| Participate in auctions | Eligible users | Eligible users | Management |
| Send private messages | Yes | Yes | — |
| Receive notifications | Yes | Yes | Announcements |
| Submit reports | Yes | Yes | Review reports |
| Access administrative dashboard | No | No | Yes |
| Manage marketplace operations | No | No | Yes |

Actual permissions are enforced by backend role authorization and business-specific ownership checks.

## 5. System Architecture

TetraXchange follows a layered, distributed microservices architecture consisting of a presentation layer, API gateway, service governance layer, business microservices and infrastructure components.

### Architecture Diagram

```mermaid
flowchart TB
    U["Buyers / Sellers / Administrators"]
    FE["Vue 3 Frontend"]
    GW["Spring Cloud API Gateway :8090"]
    NACOS["Nacos :8848"]

    U --> FE
    FE -->|"REST API / HTTPS"| GW
    GW <-->|"Service discovery"| NACOS

    subgraph ACCOUNT["Account and Administration"]
        ID["Identity Service"]
        US["User Service"]
        AD["Admin Service"]
    end

    subgraph MARKET["Marketplace"]
        PR["Product Service"]
        SE["Search Service"]
        ME["Media Service"]
        RE["Review Service"]
    end

    subgraph COMMERCE["Commerce"]
        OR["Order Service"]
        TR["Trading Service"]
        AU["Auction Service"]
    end

    subgraph ENGAGEMENT["Intelligence and Engagement"]
        AI["AI Service"]
        CH["Chat Service"]
        NO["Notification Service"]
        MO["Moderation Service"]
    end

    GW --> ID & US & AD
    GW --> PR & SE & ME & RE
    GW --> OR & TR & AU
    GW --> AI & CH & NO & MO

    ACCOUNT --> DB[("MySQL")]
    MARKET --> DB
    COMMERCE --> DB
    ENGAGEMENT --> DB

    AU --> REDIS[("Redis")]
    AI --> LLM["OpenRouter AI API"]
    ME --> STORAGE["Media Storage"]
```

### Architectural Principles

**Microservices decomposition:** Business functionality is divided into fourteen specialized services.

**Centralized API routing:** Spring Cloud Gateway provides a unified entry point for frontend REST requests.

**Service discovery:** Nacos allows services to register and discover other services dynamically.

**Service-to-service communication:** OpenFeign and HTTP-based communication support interactions between business services.

**Load balancing:** Spring Cloud LoadBalancer resolves service instances through service discovery.

**Authentication:** JWT-based authentication supports distributed identity verification.

**Modular frontend:** Vue feature modules separate authentication, marketplace, commerce, communication and administration.

**Shared infrastructure:** The current implementation uses shared MySQL infrastructure. It does not claim complete database-per-service isolation.

## 6. Microservices

The backend consists of **14 business microservices, one API Gateway and one shared common module**, totaling sixteen Maven modules.

### Service Directory

| No. | Module | Default Port | Responsibility |
|---|---|---:|---|
| 1 | api-gateway | 8090 | API routing, JWT validation and load balancing |
| 2 | service-user | 8071 | Profiles, user information and delivery addresses |
| 3 | service-identity | 8073 | Authentication, registration, credentials and JWT issuance |
| 4 | service-moderation | 8074 | Reports, moderation decisions and content oversight |
| 5 | service-notification | 8075 | Notifications and announcements |
| 6 | service-order | 8076 | COD orders, order lifecycle and auction checkout |
| 7 | service-product | 8077 | Product listings, inventory and product management |
| 8 | service-review | 8078 | Reviews and marketplace feedback |
| 9 | service-search | 8079 | Product search and discovery |
| 10 | service-trading | 8080 | Product exchange and trading requests |
| 11 | service-media | 8081 | Media and image management |
| 12 | service-chat | 8082 | Private messaging and WebSocket communication |
| 13 | service-admin | 8085 | Administrative operations and audit management |
| 14 | service-auction | 8086 | Scheduled auctions, bidding and winner selection |
| 15 | service-ai | 8095 | AI-powered marketplace functionality |
| 16 | common | — | Shared response models and reusable definitions |

Ports shown are the defaults in the repository configuration. Runtime environment settings may override applicable defaults.

### Infrastructure

| Component | Default Port | Purpose |
|---|---:|---|
| Vue development server | 3000 | Frontend development |
| MySQL | 3306 | Persistent relational storage |
| Redis | 6379 | Auction-related state and supporting operations |
| Nacos | 8848 | Service registration, discovery and configuration |
| API Gateway | 8090 | Unified backend entry point |

### Service Responsibilities

#### Identity Service

Handles authentication, account registration, credential management, role-related operations and RSA-signed JWT issuance.

#### User Service

Manages marketplace profiles, user information and delivery addresses independently from authentication credentials.

#### Product Service

Manages marketplace listings, product information, availability, inventory and seller product operations.

#### Search Service

Provides product search and discovery functionality.

#### Order Service

Manages purchasing workflows, COD orders, order status transitions and auction winner checkout.

#### Trading Service

Manages product exchange requests and their business lifecycle.

#### Auction Service

Manages scheduled auctions, participant entry, bidding, auction state, winner determination and settlement coordination.

#### Chat Service

Provides private product-related conversations, persistent message history and STOMP-based real-time messaging.

#### Notification Service

Manages user-specific notifications, unread counts, read status, announcements and internal marketplace event notifications.

#### Review Service

Manages marketplace feedback and review-related operations.

#### Media Service

Handles product images and other supported media operations.

#### Moderation Service

Handles marketplace reports, moderation decisions, report history and AI-assisted content assessment.

#### AI Service

Integrates external language and vision models to provide intelligent marketplace tools.

#### Admin Service

Coordinates administrative operations across marketplace services and provides dashboard, audit and integration management capabilities.

## 7. Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming language |
| Spring Boot 3.0.2 | Microservice application framework |
| Spring Cloud 2022.0.0 | Distributed application infrastructure |
| Spring Cloud Alibaba 2022.0.0.0-RC2 | Alibaba cloud ecosystem integration |
| Spring Cloud Gateway | API gateway and routing |
| Spring Cloud OpenFeign | Declarative inter-service HTTP communication |
| Spring Cloud LoadBalancer | Service instance resolution and load balancing |
| Spring Security | Authentication and authorization |
| OAuth2 Resource Server | JWT validation |
| MyBatis / MyBatis-Plus | Database persistence |
| Spring WebSocket | Real-time communication |
| STOMP | Messaging protocol |
| Spring Boot Actuator | Application health monitoring |
| Maven | Multi-module build and dependency management |

### Frontend

| Technology | Purpose |
|---|---|
| Vue.js 3 | Frontend framework |
| Vue Router | Client-side navigation |
| Pinia | Application state management |
| Element Plus | UI components |
| Axios | REST API communication |
| Vue I18n | Internationalization |
| Lucide Vue Next | Interface icons |
| STOMP.js | WebSocket messaging |
| Markdown-it | Markdown rendering |
| DOMPurify | HTML sanitization |
| Vue CLI | Development and production builds |
| CSS | Responsive styling and themes |

### Data and Infrastructure

| Technology | Purpose |
|---|---|
| MySQL 8 | Relational data persistence |
| Redis | In-memory data operations |
| Nacos | Service discovery and configuration |
| OpenRouter | External AI model integration |
| Git | Version control |
| GitHub | Repository hosting and collaboration |
| Netlify | Frontend hosting |
| Cloudflare Tunnel | Temporary HTTPS access to the backend |

### Development Tools

- IntelliJ IDEA
- Visual Studio Code
- Git
- Maven
- Node.js and npm
- MySQL client or MySQL Workbench
- Browser Developer Tools
- Postman or cURL

## 8. Business Workflows

### 8.1 Product Purchase

```mermaid
flowchart TD
    A["Browse Marketplace"] --> B["View Product"]
    B --> C["Select Product"]
    C --> D["Select Delivery Address"]
    D --> E["Create COD Order"]
    E --> F["Seller Processes Order"]
    F --> G["Delivery"]
    G --> H["Cash on Delivery"]
    H --> I["Order Completion"]
    I --> J["Review and Feedback"]
```

TetraXchange does not collect online payments. Payment is handled through the Cash on Delivery model.

### 8.2 Product Trading

```mermaid
flowchart TD
    A["Discover Desired Product"] --> B["Select Product to Exchange"]
    B --> C["Submit Trading Request"]
    C --> D["Recipient Reviews Request"]
    D --> E{"Decision"}
    E -->|Accept| F["Accepted Trade"]
    E -->|Reject| G["Request Rejected"]
    F --> H["Exchange Arrangement"]
    H --> I["Trade Completion"]
```

Trading provides an alternative to conventional monetary transactions by allowing users to exchange existing products.

### 8.3 Auction Workflow

```mermaid
flowchart TD
    A["Scheduled Daily Auction"] --> B["Select Eligible Product"]
    B --> C["Open Participation"]
    C --> D{"Enough Participants?"}
    D -->|No| E["Close Entry Without Starting"]
    D -->|Yes| F["Start Live Bidding"]
    F --> G["Receive and Validate Bids"]
    G --> H["Auction Ends"]
    H --> I["Determine Winner"]
    I --> J["Winner Selects Address"]
    J --> K["Create COD Order"]
    K --> L["Complete Settlement"]
```

The auction implementation supports an entry window and a participant capacity of five to ten users. The seller cannot participate in bidding on their own auction product.

Auction state updates are distributed through STOMP topics, while private acknowledgement and error messages use user-specific queues.

Winner checkout coordinates auction, inventory and order operations using the existing shared MySQL database and transactional settlement.

### 8.4 Private Messaging

```mermaid
sequenceDiagram
    participant B as Buyer
    participant C as Chat Service
    participant D as MySQL
    participant S as Seller

    B->>C: Open product conversation
    C->>D: Retrieve conversation
    D-->>C: Conversation history
    C-->>B: Return history
    B->>C: Send STOMP message
    C->>C: Validate identity and participation
    C->>D: Persist message
    C-->>B: Message acknowledgement
    C-->>S: Private message delivery
    S->>C: Mark conversation as read
    C-->>B: Read receipt
```

### 8.5 Moderation Workflow

```mermaid
flowchart TD
    A["User Identifies an Issue"] --> B["Submit Report"]
    B --> C["Validate Report"]
    C --> D["Pending Moderation"]
    D --> E["Administrator Review"]
    E --> F["Optional AI Assessment"]
    F --> G["Administrative Decision"]
    G --> H["Record Decision and History"]
```

AI-generated assessments assist human moderation rather than replacing administrative judgment.

## 9. Artificial Intelligence

TetraXchange integrates language and vision models through OpenRouter to support intelligent marketplace operations.

### AI Capabilities

| Category | Capability |
|---|---|
| Listing assistance | Generate product titles |
| Listing assistance | Generate product descriptions |
| Listing assistance | Generate product tags |
| Product classification | Suggest product categories |
| Pricing | Suggest product prices |
| Discovery | Smart product search |
| Decision support | Compare products |
| Personalization | Product recommendations |
| AI assistant | Conversational marketplace assistance |
| Computer vision | Product image analysis |
| Communication | Translation |
| Communication | Smart reply generation |
| Reviews | Review summarization |
| Trading | Intelligent trade matching |
| Trust and safety | Scam detection assistance |
| Moderation | Content moderation assistance |

The AI service also exposes history-related operations for supported AI interactions.

### AI Processing Architecture

```mermaid
flowchart LR
    A["User / AI Studio"] --> B["API Gateway"]
    B --> C["AI Service"]
    C --> D["Request Validation"]
    D --> E["OpenRouter API"]
    E --> F["Language or Vision Model"]
    F --> E
    E --> C
    C --> G["Process AI Response"]
    G --> B
    B --> A
```

AI-generated prices, recommendations, classifications and moderation assessments are advisory. They may be inaccurate and should be reviewed before consequential decisions are made.

Model availability, response latency and usage limits depend on the configured external AI provider.

## 10. Security Architecture

TetraXchange incorporates distributed authentication and authorization mechanisms.

### Authentication

- RSA-signed JSON Web Tokens.
- Centralized token issuance through Identity Service.
- JWT signature validation.
- Issuer and audience validation.
- Token expiration checks.
- Stateless resource-server authentication.

### Authorization

- Buyer, seller and administrator role restrictions.
- Resource ownership validation.
- Conversation participant validation.
- User-specific notification access.
- Administrative endpoint restrictions.
- Internal service credential validation where configured.

### Gateway Protection

- Explicit service routing.
- JWT validation for supplied bearer tokens.
- Restricted internal API access.
- Removal of internal service credentials from external requests.
- Default-deny handling for unmatched routes.

Downstream services remain responsible for endpoint-specific authentication and authorization.

### WebSocket Security

- JWT authentication through STOMP connection headers.
- Private conversation queues.
- Restricted messaging destinations.
- Participant-level authorization.
- Configured frontend origin restrictions.
- Authenticated bidding operations.

### Credential Management

Sensitive configuration must remain outside version control.

Never commit:

- Database passwords.
- JWT private keys.
- OpenRouter API keys.
- Internal service secrets.
- Real user credentials.
- Local production environment files.

Only the API Gateway should be exposed through the public demonstration tunnel. MySQL, Redis, Nacos and individual backend service ports should remain private.

## 11. Repository Structure

```text
TetraXchange/
|
|-- backend/
|   |-- pom.xml
|   |-- api-gateway/
|   |-- common/
|   |-- service-admin/
|   |-- service-ai/
|   |-- service-auction/
|   |-- service-chat/
|   |-- service-identity/
|   |-- service-media/
|   |-- service-moderation/
|   |-- service-notification/
|   |-- service-order/
|   |-- service-product/
|   |-- service-review/
|   |-- service-search/
|   |-- service-trading/
|   `-- service-user/
|
|-- frontend/
|   |-- public/
|   |-- src/
|   |   |-- components/
|   |   |-- features/
|   |   |   |-- admin/
|   |   |   |-- ai/
|   |   |   |-- auction/
|   |   |   |-- auth/
|   |   |   |-- chat/
|   |   |   |-- moderation/
|   |   |   |-- notification/
|   |   |   |-- order/
|   |   |   |-- product/
|   |   |   |-- review/
|   |   |   |-- trading/
|   |   |   `-- user/
|   |   |-- router/
|   |   |-- services/
|   |   |-- stores/
|   |   `-- App.vue
|   |-- package.json
|   |-- vue.config.js
|   `-- README.md
|
|-- .gitignore
`-- README.md
```

### Backend Organization

The business microservices generally follow a layered structure containing controllers, business services, persistence components, entities, DTOs and configuration classes. Individual module structures vary according to their responsibilities.

### Frontend Organization

The frontend follows a feature-oriented architecture. Each business feature can contain its own views, API clients, components, stores and supporting configuration.

This organization reduces coupling and improves maintainability.

## 12. Installation and Configuration

### 12.1 Prerequisites

Install the following software before running the project:

| Requirement | Version or Recommendation |
|---|---|
| Java Development Kit | Java 17 |
| Maven | 3.8 or compatible newer version |
| Node.js | Compatible LTS version |
| npm | Compatible with installed Node.js |
| MySQL | 8.0 |
| Redis | Compatible running instance |
| Nacos | 2.3.0 used in the development environment |
| Git | Recent stable version |
| OpenRouter API key | Required for AI functionality |

### 12.2 Clone the Repository

```bash
git clone https://github.com/Sabbir-Md/TetraXchange.git
cd TetraXchange
```

### 12.3 Database Setup

Create the required MySQL database.

```sql
CREATE DATABASE IF NOT EXISTS tetraxchange
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Creating the database alone is not sufficient. The required application tables, indexes, initial data and service-specific migrations must also be provisioned.

Review the available SQL files and service documentation before initializing the database.

Important SQL resources include:

- `backend/service-chat/schema.sql`
- `backend/service-admin/src/main/resources/schema.sql`
- `backend/service-auction/db/migration/`

Some foundational database schemas and migrations referenced in service documentation are not present in the inspected repository snapshot. A complete database initialization package must therefore be obtained from the development team for a fresh installation.

The current implementation uses shared MySQL infrastructure, including shared-schema transactions for auction checkout.

### 12.4 Start Nacos

For Windows:

```powershell
cd nacos\bin
.\startup.cmd -m standalone
```

For Linux or macOS:

```bash
cd nacos/bin
sh startup.sh -m standalone
```

Nacos console:

```text
http://localhost:8848/nacos
```

Configure the required service discovery and configuration entries according to the backend bootstrap files.

### 12.5 Start Redis

Start the installed Redis instance and verify connectivity.

```bash
redis-cli ping
```

Expected response:

```text
PONG
```

### 12.6 Configure Environment Variables

The backend uses environment variables for sensitive configuration.

| Variable | Purpose |
|---|---|
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| DB_URL | Database URL for applicable services |
| ADMIN_DB_USERNAME | Admin service database username |
| ADMIN_DB_PASSWORD | Admin service database password |
| JWT_PRIVATE_KEY_PATH | Identity Service RSA private key path |
| JWT_PUBLIC_KEY_PATH | RSA public key path |
| JWT_ISSUER | JWT issuer |
| JWT_AUDIENCE | JWT audience |
| NACOS_SERVER_ADDR | Nacos server address |
| OPENROUTER_API_KEY | External AI API credential |
| OPENROUTER_MODEL | Configured text model |
| OPENROUTER_VISION_MODEL | Configured vision model |
| REDIS_PORT | Redis port |
| FRONTEND_ORIGIN | Allowed frontend origin |
| CHAT_WEB_ORIGIN | Allowed chat frontend origin |
| AUCTION_WEB_ORIGIN | Allowed auction frontend origin |
| AUCTION_DB_URL | Auction database connection |
| AUCTION_ZONE | Auction business time zone |

This table lists principal configuration variables, not an exhaustive inventory. Review each service's `application.yaml`, `application.yml` and `bootstrap.yaml` for additional required settings, including internal service secrets.

Example non-sensitive local configuration in PowerShell:

```powershell
$env:NACOS_SERVER_ADDR = "127.0.0.1:8848"
$env:FRONTEND_ORIGIN = "http://localhost:3000"
$env:CHAT_WEB_ORIGIN = "http://localhost:3000"
$env:AUCTION_WEB_ORIGIN = "http://localhost:3000"
$env:JWT_ISSUER = "tetraxchange-identity"
$env:JWT_AUDIENCE = "tetraxchange-api"
```

Supply database credentials, matching RSA keys and API credentials through local environment configuration or IntelliJ run configurations.

Environment variables configured in a terminal are inherited by processes launched from that terminal. Configure them separately when launching applications through an already-running IDE.

## 13. Running the Application

### 13.1 Build the Backend

From the repository root:

```bash
cd backend
mvn clean install -DskipTests
```

This builds the multi-module backend without executing tests.

To execute the available tests:

```bash
mvn test
```

### 13.2 Start the Microservices

Open the `backend` directory as a Maven project in IntelliJ IDEA.

Start MySQL, Redis and Nacos before starting the backend applications.

A recommended startup sequence is:

1. Identity Service
2. User Service
3. Media Service
4. Product Service
5. Search Service
6. Notification Service
7. Order Service
8. Trading Service
9. Review Service
10. AI Service
11. Moderation Service
12. Chat Service
13. Auction Service
14. Admin Service
15. API Gateway

This sequence is a practical startup recommendation rather than a strict orchestration dependency graph.

Alternatively, run individual modules using Maven from the backend directory after installing shared dependencies.

```bash
mvn -pl service-identity spring-boot:run
```

```bash
mvn -pl service-user spring-boot:run
```

```bash
mvn -pl api-gateway spring-boot:run
```

Run each application in a separate terminal or IDE run configuration.

### 13.3 Verify Backend Health

```bash
curl http://localhost:8090/actuator/health
```

Expected response:

```json
{
  "status": "UP"
}
```

Gateway health does not automatically establish that every downstream service is healthy. Verify service registration in Nacos and test the required business endpoints separately.

### 13.4 Start the Frontend

Open a separate terminal.

```bash
cd frontend
npm install
npm run serve
```

Open:

```text
http://localhost:3000
```

The frontend development proxy forwards REST requests to the API Gateway, which defaults to:

```text
http://localhost:8090
```

For local real-time functionality, the chat and auction clients use their configured WebSocket endpoints.

```text
ws://localhost:8082/ws/chat
ws://localhost:8086/ws/auctions
```

### 13.5 Production Frontend Build

```bash
npm run build
```

The compiled frontend is generated in:

```text
frontend/dist/
```

## 14. API Architecture

The API Gateway uses service-based routing.

### Gateway URL Pattern

```text
/api/<service>/<original-service-path>
```

The gateway removes the first two path segments before forwarding the request to the corresponding microservice.

For example:

```text
/api/notification/notifications/MyNotifications
```

is routed to Notification Service as:

```text
/notifications/MyNotifications
```

### Representative API Endpoints

| Method | Gateway Endpoint | Purpose |
|---|---|---|
| POST | `/api/identity/identity/Register` | Register an account |
| POST | `/api/ai/ai/GenerateTitle` | Generate product title |
| POST | `/api/ai/ai/GenerateDescription` | Generate description |
| POST | `/api/ai/ai/SuggestPrice` | AI price suggestion |
| POST | `/api/ai/ai/Chat` | AI assistant |
| POST | `/api/ai/ai/AnalyzeImage` | Image analysis |
| GET | `/api/notification/notifications/MyNotifications` | User notifications |
| GET | `/api/notification/notifications/UnreadCount` | Unread count |
| PUT | `/api/notification/notifications/ReadAll` | Mark notifications as read |
| POST | `/api/moderation/moderation/Report` | Submit report |
| GET | `/api/moderation/moderation/MyReports` | Retrieve user reports |
| GET | `/api/chat/chat/conversations` | Retrieve conversations |
| POST | `/api/chat/chat/conversations` | Open conversation |
| GET | `/api/auction/auctions/today` | Current auction |
| POST | `/api/auction/auctions/{id}/join` | Join auction |
| POST | `/api/order/orders/auction/{id}/checkout` | Auction winner checkout |

This is a representative endpoint list. Refer to the controller classes for complete request formats, response models and authorization requirements.

### Response Format

Many business endpoints use the shared `Result` response structure.

```json
{
  "code": 200,
  "message": "Success",
  "data": {}
}
```

Response payloads, HTTP status codes and error formats vary according to the endpoint.

### WebSocket Interfaces

| Service | Local Endpoint | Protocol |
|---|---|---|
| Chat | `/ws/chat` on port 8082 | STOMP over WebSocket |
| Auction | `/ws/auctions` on port 8086 | STOMP over WebSocket |

Chat messaging destinations include:

```text
/app/chat/send
/user/queue/chat/messages
/user/queue/chat/ack
/user/queue/chat/read
/user/queue/chat/errors
```

Auction destinations include:

```text
/app/auctions/{id}/bid
/topic/auctions/{id}
/user/queue/auction-ack
/user/queue/auction-errors
```

Public WebSocket connectivity through the current demonstration gateway remains a known limitation.

## 15. Deployment

### Live Demonstration

**Website:** https://tetraxchange.netlify.app

The current demonstration uses a hybrid deployment model.

```mermaid
flowchart TD
    U["Public User"]
    N["Netlify - Vue Frontend"]
    C["Cloudflare HTTPS Tunnel"]
    G["Local API Gateway :8090"]

    U -->|"HTTPS"| N
    N -->|"REST API Proxy"| C
    C --> G

    subgraph HOST["Development Host"]
        G --> M["14 Business Microservices"]
        M <-->|"Service Discovery"| S["Nacos"]
        M --> D[("MySQL")]
        M --> R[("Redis")]
    end

    M --> A["External AI Provider"]
```

### Deployment Components

| Component | Hosting |
|---|---|
| Frontend | Netlify |
| API Gateway | Development host |
| Business microservices | Development host |
| MySQL | Development host |
| Redis | Development host |
| Nacos | Development host |
| Public HTTPS connectivity | Cloudflare Tunnel |
| AI model inference | External AI provider |

### Deployment Procedure

1. Start the required infrastructure and backend services.
2. Verify API Gateway health.
3. Establish a temporary Cloudflare Tunnel to the API Gateway.
4. Update the local Netlify REST proxy configuration to reference the active tunnel.
5. Build the Vue frontend.
6. Deploy the compiled frontend to the existing Netlify site.
7. Verify authentication and marketplace functionality.

Example frontend deployment commands:

```bash
cd frontend
npm run build
netlify status
netlify deploy --prod --dir=dist --no-build
```

The Netlify CLI must already be installed, authenticated and linked to the intended site.

### Availability Notice

The public demonstration depends on the development host and its temporary Cloudflare Tunnel.

The frontend may remain accessible while backend functionality is unavailable if the host is offline or the tunnel has stopped.

Temporary tunnel addresses are not permanent production configuration and should not be committed to the repository.

The current public deployment is intended for project demonstrations rather than guaranteed production availability.

## 16. Testing and Verification

The following scenarios form the recommended functional and integration verification checklist.

| Module | Verification Scenario |
|---|---|
| Identity | Registration, login and token validation |
| User | Profile and delivery address management |
| Product | Create, edit and retrieve listings |
| Search | Search, filtering and product discovery |
| Order | COD order creation and status transitions |
| Trading | Submit, accept and reject trade requests |
| Auction | Join auction, bid and complete winner checkout |
| Chat | Send messages between two authorized accounts |
| Notification | Unread count, popups and read operations |
| Review | Submit and retrieve marketplace reviews |
| Media | Upload and retrieve product images |
| Moderation | Submit and process reports |
| AI | Text generation, image analysis and assistant responses |
| Admin | Role-restricted administrative operations |
| Gateway | Service routing and unauthorized request handling |
| Nacos | Service registration and discovery |

### Security Verification

- Verify that expired or invalid tokens are rejected.
- Verify that users cannot access other users' private conversations.
- Verify notification ownership restrictions.
- Verify administrator-only endpoint restrictions.
- Verify that unauthorized bidding operations are rejected.
- Verify that internal endpoints are not accessible publicly.
- Verify that credentials and private keys are excluded from Git.

### Local Real-Time Demonstration

Chat and live auction functionality should currently be demonstrated using the local frontend and local WebSocket services.

Public REST functionality can be demonstrated through Netlify when the backend tunnel is available.

The presence of this checklist does not imply that all scenarios have passed automated integration testing.

## 17. Development Workflow

The project uses Git and GitHub for collaborative development.

### Recommended Branch Structure

```text
main
develop
feature/*
fix/*
```

| Branch | Purpose |
|---|---|
| main | Stable integrated project |
| develop | Integration of ongoing development |
| feature/* | Independent feature development |
| fix/* | Bug fixes and maintenance |

### Example Feature Workflow

```bash
git switch develop
git pull origin develop
git switch -c feature/example-feature
```

After completing development:

```bash
git add <changed-files>
git commit -m "feat: implement example feature"
git push -u origin feature/example-feature
```

Create a pull request for review and integration.

### Commit Conventions

```text
feat: introduce a new feature
fix: resolve a bug
docs: update documentation
refactor: improve code organization
test: add or update tests
chore: maintain project configuration
style: update formatting or interface styling
```

### Contribution Guidelines

- Work within the assigned service or frontend feature.
- Avoid unrelated modifications.
- Preserve existing API contracts where possible.
- Document new endpoints and configuration requirements.
- Validate changes before integration.
- Review authentication and authorization requirements.
- Never commit credentials, private keys or temporary deployment settings.
- Resolve merge conflicts before pushing integrated changes.

## 18. Current Limitations

TetraXchange is a functional academic software architecture project with ongoing development and integration work.

The current limitations include:

- Public WebSocket connectivity through the gateway remains unresolved; local chat and auction demonstrations are supported.
- The temporary Cloudflare Tunnel depends on the availability of the development host.
- The backend does not currently have permanent independent cloud hosting.
- Database-per-service isolation is not fully implemented.
- Complete database bootstrap and migration resources need to be consolidated.
- Auction checkout currently relies on shared-schema transactions.
- Unclaimed auction winner expiration and stock restoration require further development.
- Chat uses an initial single-instance messaging architecture rather than a distributed message broker.
- AI functionality depends on external model availability and usage limits.
- Email OTP verification is not currently implemented.
- Comprehensive automated integration, security and performance testing remains necessary.
- Online payment processing is intentionally excluded in favor of Cash on Delivery.

These limitations are documented to distinguish the current implementation from future production-hardening objectives.

## 19. Future Enhancements

### Architecture and Infrastructure

- Permanent cloud backend deployment.
- Stable HTTPS API and WebSocket domains.
- Secure public WebSocket handshake integration.
- Containerization of backend services.
- Docker Compose development environment.
- Automated CI/CD pipelines.
- Distributed messaging and event-driven communication.
- Improved database ownership boundaries.
- Centralized logging and distributed tracing.
- Service-level monitoring and alerting.
- Circuit breaking and rate limiting.

### Marketplace Functionality

- Email OTP verification.
- Advanced account recovery.
- Enhanced personalized recommendations.
- Improved product image analysis.
- Advanced fraud detection.
- Expanded auction settlement and expiration handling.
- Improved notification delivery mechanisms.
- Enhanced marketplace analytics.
- Accessibility improvements.

### Quality Assurance

- Automated unit and integration testing.
- End-to-end frontend testing.
- Load and performance testing.
- Security regression testing.
- Complete API documentation.
- Automated database migrations.
- Disaster recovery and backup procedures.

## 20. Development Team

### Team Tetraverse

| Team Member | Contribution |
|---|---|
| Md Mahamudul Hasan Sabbir | Frontend architecture, UI development, frontend integration and deployment |
| Shaon Debnath | Backend microservice development and integration |
| Islam Sahedul | Backend microservice development and integration |
| Ahamed Foysal | Backend microservice development and integration |

The project is developed collaboratively, with responsibilities distributed across frontend development, business microservices, infrastructure, integration and testing.

### Academic Information

| Field | Details |
|---|---|
| University | China University of Petroleum (East China) |
| Department | Software Engineering |
| Course | Architecture-Based Software Development |
| Semester | Seventh Semester |
| Team | Tetraverse |
| Project | TetraXchange |
| Project Type | AI-powered distributed marketplace |

## 21. License and Usage

TetraXchange was developed as an academic software engineering project.

No specific open-source license is declared in this README. Refer to the repository's license information, if provided, before copying, redistributing or commercially using the project.

## 22. Project Links

- **GitHub Repository:** https://github.com/Sabbir-Md/TetraXchange
- **Live Demonstration:** https://tetraxchange.netlify.app

---

## Conclusion

TetraXchange demonstrates how microservices architecture, artificial intelligence, real-time communication and modern frontend technologies can be combined to develop a comprehensive second-hand marketplace.

By integrating fourteen specialized business microservices with centralized API routing, service discovery, distributed authentication and a modular frontend, the project provides a practical foundation for an extensible marketplace system.

TetraXchange goes beyond conventional buying and selling by incorporating product exchange, competitive auctions, intelligent assistance, private communication and community trust mechanisms into one integrated platform.

---

**TetraXchange — Giving products a second life through intelligent commerce.**

Developed by Team Tetraverse · 2026
