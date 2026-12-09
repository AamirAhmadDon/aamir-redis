# AamirCache

A lightweight, Redis-inspired in-memory key-value cache built with Java. This project explores caching fundamentals, data persistence, concurrency, TCP networking, and a RESP-inspired command protocol.

AamirCache is a learning project and is not intended to be a drop-in replacement for Redis.

## Features

### Core Cache Operations
- `SET` – Store a key-value pair.
- `GET` – Retrieve a value by key.
- `DEL` – Delete a key.
- `EXISTS` – Check whether a key exists.
- `SIZE` – Return the number of stored entries.

### Expiration Management
- `EXPIRE` – Assign a time-to-live (TTL) to a key.
- `TTL` – Retrieve the remaining lifetime of a key.
- Lazy expiration of expired entries.

### Data Persistence
- Custom binary persistence format.
- Save and load cache snapshots.
- Preserve expiration information across persistence.
- Validate persistence files and reject corrupted data.
- Protect existing cache data when loading an invalid snapshot.

### TCP Networking
- TCP server running on port `6379`.
- Client-server communication through sockets.
- Multiple concurrent client connections.
- Fixed-size worker thread pool.

### RESP-Inspired Protocol
- RESP-style arrays and bulk strings for commands.
- Simple string, error, integer, and bulk string responses.
- UTF-8 support.
- Validation of incoming protocol messages.

The implementation supports a subset of RESP concepts; it does not implement the complete Redis RESP2 specification.

### Thread Safety
- Synchronized cache operations.
- Concurrent access to shared cache data.
- Automated concurrency tests.

## Technologies Used

- Java 17
- Maven
- Java Collections Framework (`HashMap`)
- Java Socket API
- JUnit 5

## Project Structure

```text
aamir-cache/
├── src/
│   ├── main/
│   │   └── java/com/aamir/cache/
│   │       ├── Cache.java
│   │       ├── CacheClient.java
│   │       ├── CacheServer.java
│   │       ├── CommandHandler.java
│   │       ├── PersistenceManager.java
│   │       ├── RespParser.java
│   │       └── RespSerializer.java
│   └── test/
│       └── java/com/aamir/cache/
│           ├── CacheTest.java
│           ├── CacheConcurrencyTest.java
│           └── RespProtocolTest.java
├── pom.xml
└── README.md
```

## Requirements

- JDK 17 or later.
- Apache Maven.

## Getting Started

Clone the repository:

```bash
git clone https://github.com/AamirAhmadDon/aamir-redis.git
```

Navigate to the project directory:

```bash
cd aamir-cache
```

Compile and run the automated tests:

```bash
mvn clean test
```

## Running AamirCache

The server and client must run in separate terminals.

### 1. Start the server

```bash
mvn exec:java "-Dexec.mainClass=com.aamir.cache.CacheServer"
```

The server listens on port `6379`.

### 2. Start the client

In another terminal:

```bash
mvn exec:java "-Dexec.mainClass=com.aamir.cache.CacheClient"
```

The client connects to the local server.

## Supported Commands

| Command | Description | Example |
|---|---|---|
| PING | Check server connectivity | `PING` |
| SET | Store a value | `SET fighter Aamir Ahmed` |
| GET | Retrieve a value | `GET fighter` |
| DEL | Delete a key | `DEL fighter` |
| EXISTS | Check key existence | `EXISTS fighter` |
| SIZE | Get cache size | `SIZE` |
| EXPIRE | Set expiration in seconds | `EXPIRE fighter 60` |
| TTL | Check remaining lifetime | `TTL fighter` |
| QUIT | Close the client connection | `QUIT` |

## Testing

The project uses JUnit 5 and Maven Surefire.

Run the complete test suite:

```bash
mvn clean test
```

The tests cover:
- Basic cache operations.
- Persistence and data validation.
- Expiration handling.
- Concurrent reads and writes.
- RESP command parsing and serialization.

## Project Goals

AamirCache was developed incrementally to explore how a simple in-memory data structure can evolve into a network-accessible cache server.

The project focuses on understanding:
- Key-value storage.
- Time-to-live management.
- Binary data persistence.
- Thread safety and concurrent execution.
- TCP client-server communication.
- Protocol parsing and serialization.

## Author

Aamir Ahmed

GitHub: https://github.com/AamirAhmadDon