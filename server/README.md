# TicTacToe Socket.IO server

Realtime multiplayer for the Android client.

## Run locally

```bash
cd server
npm install
npm start
# Listening on http://localhost:3000
```

The Android client defaults to `http://10.0.2.2:3000` (emulator loopback).
Override with `-PSOCKET_SERVER_URL=https://your-server.example.com` at build time
or by editing `app/build.gradle`.

## Deploy

Any Node-friendly host works — Render, Fly.io, Railway, a small VPS. Make sure
to expose port `3000` and enable WebSockets / sticky sessions.

## Protocol

Client → Server: `identify`, `findMatch`, `cancelMatch`, `createRoom`,
`joinRoom`, `makeMove`, `leaveRoom`, `sendRematch`.

Server → Client: `connected`, `searching`, `matchFound`, `roomCreated`,
`roomWaiting`, `roomJoined`, `roomFull`, `gameState`, `moveRejected`,
`opponentLeft`, `gameOver`, `errorEvent`.

All payloads are JSON. See `server.js` and
`np/com/prabeshghimire/apps/tictactoe/network/SocketEvents.kt` for the
authoritative shape.
