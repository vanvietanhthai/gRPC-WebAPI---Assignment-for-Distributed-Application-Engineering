# gRPC & Web API – Assignment 2

Assignment 2 for the *Distributed Application Engineering* course. The project has two parts:

1. **gRPC**: a custom gRPC service that sits between a console client and the course's gRPC server. It fetches math tasks, lets the user solve the "easy" ones by hand and solves the rest automatically.
2. **Web API**: a console application that calls public REST APIs (country data and recipes) and prints the results.

## Table of Contents
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Part 1: gRPC](#part-1-grpc)
- [Part 2: Web API](#part-2-web-api)
- [Troubleshooting](#troubleshooting)
- [Author](#author)

## Architecture

```
MyClient ──gRPC (MyService, localhost:9008)──▶ MyServer ──gRPC (Assignment2)──▶ Course gRPC server
```

- `MyClient` talks only to our own `MyService` on `localhost:9008`.
- `MyServer` implements `MyService`, builds the auth string, and forwards requests to the course server (`Assignment2` service).
- Every request to the course server carries an auth string: the hex-encoded SHA-256 hash of `email + matrikelNr` (leading zeros of the matriculation number removed). See `AuthEncoder`.

## Tech Stack
- Java 17+
- Maven
- gRPC Java 1.54.1 and Protocol Buffers 3.21.7 (generated with `protobuf-maven-plugin`)
- Apache Commons Codec (SHA-256 / hex encoding)
- Apache HttpClient 5 (`URIBuilder`), Java `java.net.http.HttpClient`, `org.json`

## Project Structure
```
.
├── pom.xml
└── src/main
    ├── proto
    │   ├── assignment2.proto      # Course server API (Dummy, Math tasks, Zombie Apocalypse, Fortune Teller)
    │   └── MyProto.proto          # Our own service: MyService (CreateMathTask, SolveMathTask)
    └── java/de/tub
        ├── grpc
        │   ├── SimpleClient.java  # Template client: calls the course server's Dummy RPC to test auth
        │   └── auth
        │       ├── AuthEncoder.java  # Generates the auth string
        │       ├── MyServer.java     # Our gRPC server (port 9008), proxies to the course server
        │       └── MyClient.java     # Interactive console client for MyService
        └── web
            ├── SimpleAPICall.java # Template: World Bank API example
            └── MyAPICall.java     # Our app: REST Countries + API Ninjas recipes
```

## Getting Started

### Prerequisites
- JDK 17 or later
- Maven 3.x
- Internet access (Maven downloads `protoc` and the gRPC plugin; the apps call external servers)

### Clone
```bash
git clone https://github.com/vanvietanhthai/gRPC-WebAPI---Assignment-for-Distributed-Application-Engineering.git
cd gRPC-WebAPI---Assignment-for-Distributed-Application-Engineering
```

### Generate code and build
The gRPC classes are generated from the `.proto` files during `generate-sources`:
```bash
mvn clean compile
```

## Part 1: gRPC

### 1. Check your auth (optional)
In `SimpleClient.java`, replace `isisEmail` and `isisMatrikelNr` with your own ISIS e-mail and matriculation number, then run it. A successful `Dummy` response means the auth string is correct.
```bash
mvn compile exec:java -Dexec.mainClass="de.tub.grpc.SimpleClient"
```

### 2. Start the server
```bash
mvn compile exec:java -Dexec.mainClass="de.tub.grpc.auth.MyServer"
```
The server listens on port `9008`.

### 3. Start the client (in a second terminal)
```bash
mvn compile exec:java -Dexec.mainClass="de.tub.grpc.auth.MyClient"
```

### How the client works
1. Enter your TU Berlin e-mail and registration number.
2. The server creates a math task on the course server and returns the sub-tasks (`firstNumber`, `secondNumber`, `operation`).
3. The client asks whether you want to solve some tasks yourself. Choose tasks by their sub-task ID and type your answers.
4. All remaining tasks are solved automatically by the server (`+`, `-`, `*`, `/`, `%`).
5. The server submits all solutions to the course server and returns a message plus the automatically computed solutions.
6. If one of your answers is wrong, the client requests the results of all tasks and prints them.

### `MyService` (MyProto.proto)
| RPC | Request → Response | Purpose |
|-----|--------------------|---------|
| `CreateMathTask` | `AskForTaskRequest` (email, matrikelNr) → `AskForTaskResponse` (list of `Task`) | Get a new set of math sub-tasks |
| `SolveMathTask` | `SolutionRequest` (check, solutions, unDoTask) → `SolutionResponse` (message, autoSolution) | Submit your answers; the server solves the tasks in `unDoTask` |

The `check` field of `SolutionRequest`: `0` = user solved some tasks, `1` = all tasks are solved automatically, `2` = reveal all results after a wrong answer.

### Course server API (assignment2.proto)
The `Assignment2` service provided by the course offers `Dummy`, `CreateMathTask`, `GetMathTask`, `SolveMathTask`, `ZombieApocalypse` and `FortuneTeller`. This project uses `CreateMathTask`, `GetMathTask`, `SolveMathTask` and `Dummy`.

## Part 2: Web API

`MyAPICall` is an interactive console app:

1. Choose a region (`Africa`, `Americas`, `Asia`, `Europe`, `Oceania`) and the app lists its countries using the [REST Countries](https://restcountries.com/) API (`/v3.1/region/{region}`).
2. Enter one or more country names to see details: official name, independence, population, capital(s) with coordinates, time zones, status, region and subregion (`/v3.1/name/{name}`).
3. Optionally look up recipes of that country using the [API Ninjas Recipe API](https://api-ninjas.com/api/recipe) (`/v1/recipe?query=...`).

Run it with:
```bash
mvn compile exec:java -Dexec.mainClass="de.tub.web.MyAPICall"
```

The recipe lookup requires an API Ninjas key, sent in the `X-Api-Key` header in `MyAPICall.java`. Use your own key.

`SimpleAPICall` is the course template and queries the World Bank API.

## Troubleshooting
If you run into gRPC errors (for example classes such as `Assignment2Grpc` are not found):

1. Make sure the template files were not changed unintentionally.
2. In the project settings, use a JDK of at least version 17.
3. Run the Maven goals `protobuf:compile` and then `protobuf:compile-custom`, then reload the Maven project.
4. You should now be able to run the application.

Tip for web debugging: first try your API calls with a tool such as Postman or the IntelliJ built-in HTTP editor (an `.http` file), then transform them into Java code. Many APIs also provide a Swagger interface.

## Notes
- The server keeps the auth string and task ID in static fields, so it supports one user session at a time.
- Traffic is sent without TLS (`InsecureChannelCredentials`); this is meant for the assignment only.

## Author
[vanvietanhthai](https://github.com/vanvietanhthai)
