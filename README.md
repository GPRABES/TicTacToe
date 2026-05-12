# TicTacToe

A polished Android Tic-Tac-Toe with **realtime online multiplayer (Socket.IO)**,
**Firebase Auth + Firestore sync**, and a refreshed Material 3 UI.

## Features

- **Modes** — Versus AI (with simple heuristic strategy), local 2-player, and
  **online multiplayer** with matchmaking + private rooms (6-letter codes).
- **Accounts** — Firebase Email/Password, anonymous guest, and password reset.
  Falls back to a local-only "guest" if Firebase isn't configured.
- **Cloud sync** — Profile (wins/losses/draws/rating) and match history sync to
  Firestore and mirror to a local Room database, so the app works offline and
  re-syncs on reconnect.
- **Polished UI/UX** — Gradient cards, animated cells, dark/light themes,
  empty/loading/error states, offline banner, status pills, animated boards.
- **Robust** — Network connectivity observer, Socket.IO reconnection,
  graceful Firestore unavailable handling, persistent Room cache.

## Getting started

### 1. Firebase (optional, but recommended for full feature set)

The app builds and runs without Firebase, but you'll only have local-only mode
(no account sync, no rating leaderboard).

1. Create a Firebase project at https://console.firebase.google.com
2. Add an Android app with package `np.com.prabeshghimire.apps.tictactoe`
3. Download `google-services.json` into `app/`
4. Enable **Authentication → Email/Password** and **Anonymous** providers
5. Enable **Firestore Database** in production or test mode
6. Suggested Firestore security rules:

   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{uid} {
         allow read, write: if request.auth != null && request.auth.uid == uid;
         match /matches/{matchId} {
           allow read, write: if request.auth != null && request.auth.uid == uid;
         }
       }
     }
   }
   ```

### 2. Socket.IO server

Run the bundled Node.js server (see [`server/`](server/)):

```bash
cd server
npm install
npm start
```

By default the Android client points at `http://10.0.2.2:3000` (emulator
loopback). To point at a deployed server, build with:

```bash
./gradlew assembleDebug -PSOCKET_SERVER_URL=https://your-server.example.com
```

### 3. Build the app

```bash
./gradlew assembleDebug
```

## Architecture

```
app/
├── TicTacToeApp.kt              (singleton DI container)
├── auth/                        (Firebase Auth wrapper + ViewModel)
├── data/
│   ├── local/                   (Room DB, DAOs, DataStore settings)
│   ├── remote/                  (Firestore client)
│   └── repository/              (User + History repositories with sync)
├── model/                       (domain + Room entities)
├── network/                     (Socket.IO client, connectivity observer)
├── ui/
│   ├── theme/                   (Material 3 theme, colors, typography)
│   ├── components/              (Avatar, buttons, banners, empty states)
│   ├── auth/                    (Login + Sign-up screens)
│   └── online/                  (Lobby + game screens)
└── viewmodel/                   (TicTacToe, History, Online, Main, Auth)
```

The local game logic remained in `TicTacToeViewModel` and is now plugged into
the unified repository layer (results auto-sync to Firestore).
Online play lives in `OnlineGameViewModel`, driven by `SocketManager`.

## Socket protocol

See [`server/README.md`](server/README.md) and
[`SocketEvents.kt`](app/src/main/java/np/com/prabeshghimire/apps/tictactoe/network/SocketEvents.kt).
