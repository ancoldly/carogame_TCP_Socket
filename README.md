# Caro Online

A two-player Caro (Gomoku) desktop game in Java. Players connect to a central server over TCP sockets, meet in rooms and play in real time.

## Features

- Registration and login
- Quick play, which joins an open room or creates one
- Public and password-protected rooms, with search by room name
- An 18 × 18 board where five in a row wins
- A 60-second limit for each turn
- Lobby chat and in-room chat
- A leaderboard, with 10 points for each win

## Tech stack

Java 19, Swing, TCP sockets, JDBC, MySQL

## How it works

The server gives each client its own thread. Clients send a command such as `LOGIN`, `CREATE_ROOM`, `MOVE_ON` or `CHAT_MESSAGE`, followed by its arguments on separate lines. The server validates each move, stores it in MySQL and broadcasts the result.

```text
Swing client ──┐
               ├── TCP :1807 ── Game server ── JDBC ── MySQL
Swing client ──┘
```

## Getting started

You need JDK 19, MySQL and [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) 8.

1. Clone the repository, open it in IntelliJ IDEA and add the Connector/J JAR as a library.

2. Create a database named `carogame`. The repository has no SQL script, but the code uses these tables:

   | Table | Columns |
   | --- | --- |
   | `users` | `id`, `email`, `username`, `password`, `avatar` |
   | `player` | `player_id`, `user_id`, `nickname`, `score`, `is_ai`, `total_games`, `wins` |
   | `rooms` | `id`, `room_name`, `password`, `status`, `player1_id`, `player2_id`, `created_at`, `updated_at` |
   | `MoveOn` | `room_name`, `player_id`, `x`, `y`, `timestamp` |
   | `games` | `player1_id`, `player2_id`, `winner_id` |

3. Set the server address in `src/server/config/Config.java` and the database connection in `src/server/connectDB/ConnectMySQL.java`. Both contain a LAN address, so use `localhost` to run everything on one machine.

4. Run `server.MainServer`, then run `client.MainClient` once for each player.

## Project structure

```text
src/
├── client/
│   ├── authentication/   # Login and registration windows
│   ├── models/
│   └── view/             # Lobby, waiting room, board and leaderboard
└── server/
    ├── authentication/   # Accounts and player records
    ├── config/           # Host and port
    ├── connectDB/
    ├── service/          # Rooms, moves and win detection
    └── utils/            # Salted SHA-256 password hashing
```
