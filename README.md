# Responsible Consumption gRPC

A Java desktop game that encourages greener everyday choices. Users look up the carbon impact of products, log how they travel, and check on a virtual pet.

Built as a Distributed Systems assignment on the theme of [UN Sustainable Development Goal 12: Responsible Consumption and Production](https://sdgs.un.org/goals/goal12).

## Features

- **Login:** sign in with a user ID and password
- **Product lookup:** see a product's manufacturer, material, carbon figure and impact points
- **Activity tracking:** log walk, metro and bus trips, then get total credit and carbon
- **Virtual pet:** view the pet's level and credit

## Services

All four services run on one gRPC server, and together they cover every gRPC communication type.

| Service | Method | Type |
|---|---|---|
| `LoginService` | `LoginSystem`, `LogoutSystem` | Unary |
| `ProductTrack` | `PurchaseTrack` | Bidirectional streaming |
| `ActivityTrack` | `TrackActivity` | Client streaming |
| `VirtualPet` | `GetPetStatus` | Server streaming |

The server registers itself with jmDNS. The client searches for it for up to 3 seconds, then falls back to `localhost:50051`.

![Diagram of the proto files, generated gRPC classes and server classes](gRPC_ImplBseDiagram.drawio.png)

## Tech Stack

Java 8, gRPC, Protocol Buffers, jmDNS, Swing with [FlatLaf](https://www.formdev.com/flatlaf/), Maven

## Getting Started

You need JDK 8 or later and Maven.

**1. Clone and build**

```bash
git clone https://github.com/CHUNYEN1109/responsible-consumption-grpc.git
cd responsible-consumption-grpc
mvn clean compile
```

The build generates the gRPC classes from the `.proto` files into `target/generated-sources`. It downloads the right `protoc` for your machine, Apple Silicon included.

**2. Start the server**

```bash
mvn exec:java -Dexec.mainClass="userAndServer.RegisterServer"
```

**3. Start the client in a second terminal**

```bash
mvn exec:java -Dexec.mainClass="userAndServer.RCPgameClient"
```

**Run the tests**

```bash
mvn test
```

The tests start the services in-process, call them through the client and click through the main window's cards, so no server or screen is needed. To check a running server instead, run the `ClientTest` class, which calls every service once.

### Sample data

| Use | Values |
|---|---|
| Login (ID / password) | `u1` / `password1`, `u2` / `password2` |
| Product IDs | `A01`, `A02`, `A03` |

## Project Structure

```
src/main/
├── Proto/              gRPC service definitions
└── java/
    ├── data/           Models and in-memory sample data
    ├── dissys/ca1dis/  Service implementations and Swing screens
    ├── jmdns/          Service registration and discovery
    └── userAndServer/  Server and client entry points
```

## Current Limitations

- Data is held in memory, with no database
- The virtual pet returns fixed values and is not yet linked to user activity
- Connections are unencrypted and passwords are stored in plain text, so use it for local demos only
- Login is enforced only by the client GUI: the server issues no session or token, so the product, sustainability and pet services answer any client, logged in or not
