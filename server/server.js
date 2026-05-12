/**
 * TicTacToe realtime server.
 * Run with: npm install && npm start
 *
 * The Android client expects the events declared in
 * np.com.prabeshghimire.apps.tictactoe.network.SocketEvents.
 */

const express = require('express');
const http = require('http');
const { Server } = require('socket.io');

const app = express();
const server = http.createServer(app);
const io = new Server(server, {
  cors: { origin: '*' },
  pingInterval: 20000,
  pingTimeout: 25000
});

const PORT = process.env.PORT || 3000;

app.get('/', (_req, res) => res.send('TicTacToe Socket Server'));

// uid -> { socketId, name, avatar }
const users = new Map();
// roomId -> { id, players: [], turn, board, status, createdAt, isPrivate, lastActiveAt }
const rooms = new Map();
// matchmaking queue (socket ids)
const queue = [];

const WIN_LINES = [
  [0, 1, 2], [3, 4, 5], [6, 7, 8],
  [0, 3, 6], [1, 4, 7], [2, 5, 8],
  [0, 4, 8], [2, 4, 6]
];

function emptyBoard() { return Array(9).fill(null); }
function genRoomId() {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
  let id = '';
  for (let i = 0; i < 6; i++) id += chars[Math.floor(Math.random() * chars.length)];
  return id;
}
function winner(board) {
  for (const line of WIN_LINES) {
    const [a, b, c] = line;
    if (board[a] && board[a] === board[b] && board[a] === board[c]) {
      return { symbol: board[a], line };
    }
  }
  return null;
}

function broadcastGameState(room) {
  const [p1, p2] = room.players;
  if (!p1 || !p2) return;
  const state = {
    board: room.board,
    currentTurn: room.turn
  };
  io.to(p1.socketId).emit('gameState', state);
  io.to(p2.socketId).emit('gameState', state);
}

function startMatch(socket1, socket2, isPrivate = false, roomId = null) {
  const a = socket1.data.user;
  const b = socket2.data.user;
  if (!a || !b) return;

  const id = roomId || genRoomId();
  const room = {
    id,
    players: [
      { ...a, socketId: socket1.id, symbol: 'X' },
      { ...b, socketId: socket2.id, symbol: 'O' }
    ],
    turn: a.uid,
    board: emptyBoard(),
    isPrivate,
    createdAt: Date.now(),
    lastActiveAt: Date.now()
  };
  rooms.set(id, room);
  socket1.join(id);
  socket2.join(id);

  socket1.emit('matchFound', {
    roomId: id,
    mySymbol: 'X',
    startingTurn: a.uid,
    opponent: { uid: b.uid, name: b.name, avatar: b.avatar, symbol: 'O', rating: b.rating || 1000 }
  });
  socket2.emit('matchFound', {
    roomId: id,
    mySymbol: 'O',
    startingTurn: a.uid,
    opponent: { uid: a.uid, name: a.name, avatar: a.avatar, symbol: 'X', rating: a.rating || 1000 }
  });
}

io.on('connection', (socket) => {
  socket.emit('connected', { socketId: socket.id });

  socket.on('identify', (payload = {}) => {
    const user = {
      uid: payload.uid || socket.id,
      name: payload.name || 'Player',
      avatar: payload.avatar || '',
      rating: payload.rating || 1000
    };
    socket.data.user = user;
    users.set(user.uid, { socketId: socket.id, ...user });
  });

  socket.on('findMatch', () => {
    if (!socket.data.user) {
      socket.emit('errorEvent', { message: 'Identify first.' });
      return;
    }
    if (queue.find(id => id === socket.id)) return;
    const opponentId = queue.shift();
    if (opponentId && opponentId !== socket.id) {
      const opponent = io.sockets.sockets.get(opponentId);
      if (opponent) {
        startMatch(opponent, socket);
        return;
      }
    }
    queue.push(socket.id);
    socket.emit('searching', {});
  });

  socket.on('cancelMatch', () => {
    const idx = queue.indexOf(socket.id);
    if (idx >= 0) queue.splice(idx, 1);
  });

  socket.on('createRoom', () => {
    if (!socket.data.user) {
      socket.emit('errorEvent', { message: 'Identify first.' });
      return;
    }
    const id = genRoomId();
    const me = socket.data.user;
    const room = {
      id,
      players: [{ ...me, socketId: socket.id, symbol: 'X' }],
      turn: me.uid,
      board: emptyBoard(),
      isPrivate: true,
      createdAt: Date.now(),
      lastActiveAt: Date.now()
    };
    rooms.set(id, room);
    socket.join(id);
    socket.emit('roomCreated', { roomId: id, symbol: 'X' });
    socket.emit('roomWaiting', { roomId: id, symbol: 'X' });
  });

  socket.on('joinRoom', ({ roomId } = {}) => {
    if (!socket.data.user) {
      socket.emit('errorEvent', { message: 'Identify first.' });
      return;
    }
    const room = rooms.get(roomId);
    if (!room) {
      socket.emit('errorEvent', { message: 'Room not found.' });
      return;
    }
    if (room.players.length >= 2) {
      socket.emit('roomFull', { roomId });
      return;
    }
    const me = socket.data.user;
    room.players.push({ ...me, socketId: socket.id, symbol: 'O' });
    room.lastActiveAt = Date.now();
    socket.join(roomId);

    const [creator, joiner] = room.players;
    const creatorSocket = io.sockets.sockets.get(creator.socketId);
    if (creatorSocket) {
      creatorSocket.emit('roomJoined', {
        roomId,
        mySymbol: 'X',
        startingTurn: creator.uid,
        opponent: { uid: joiner.uid, name: joiner.name, avatar: joiner.avatar, symbol: 'O', rating: joiner.rating || 1000 }
      });
    }
    socket.emit('roomJoined', {
      roomId,
      mySymbol: 'O',
      startingTurn: creator.uid,
      opponent: { uid: creator.uid, name: creator.name, avatar: creator.avatar, symbol: 'X', rating: creator.rating || 1000 }
    });
  });

  socket.on('makeMove', ({ roomId, index } = {}) => {
    const room = rooms.get(roomId);
    if (!room) return socket.emit('moveRejected', { reason: 'Room not found.' });
    const me = socket.data.user;
    if (!me) return socket.emit('moveRejected', { reason: 'Identify first.' });
    if (room.turn !== me.uid) return socket.emit('moveRejected', { reason: 'Not your turn.' });
    if (index < 0 || index > 8 || room.board[index] != null)
      return socket.emit('moveRejected', { reason: 'Invalid cell.' });

    const player = room.players.find(p => p.uid === me.uid);
    if (!player) return socket.emit('moveRejected', { reason: 'You are not in this room.' });
    room.board[index] = player.symbol;
    room.lastActiveAt = Date.now();

    const w = winner(room.board);
    const draw = !w && room.board.every(c => c !== null);

    const opponent = room.players.find(p => p.uid !== me.uid);
    room.turn = opponent ? opponent.uid : me.uid;
    broadcastGameState(room);

    if (w) {
      io.to(roomId).emit('gameOver', {
        winnerUid: player.uid,
        isDraw: false,
        winningLine: w.line
      });
    } else if (draw) {
      io.to(roomId).emit('gameOver', { winnerUid: null, isDraw: true, winningLine: null });
    }
  });

  socket.on('sendRematch', ({ roomId } = {}) => {
    const room = rooms.get(roomId);
    if (!room || room.players.length < 2) return;
    room.board = emptyBoard();
    room.turn = room.players[0].uid;
    [room.players[0].symbol, room.players[1].symbol] = ['O', 'X'];
    io.to(roomId).emit('roomJoined', {
      roomId,
      startingTurn: room.turn,
      mySymbol: 'X',
      opponent: room.players[1]
    });
    broadcastGameState(room);
  });

  socket.on('leaveRoom', ({ roomId } = {}) => {
    handleLeave(socket, roomId);
  });

  socket.on('disconnect', () => {
    const idx = queue.indexOf(socket.id);
    if (idx >= 0) queue.splice(idx, 1);
    for (const [rid, room] of rooms.entries()) {
      if (room.players.some(p => p.socketId === socket.id)) {
        handleLeave(socket, rid);
      }
    }
    const user = socket.data.user;
    if (user) users.delete(user.uid);
  });
});

function handleLeave(socket, roomId) {
  const room = rooms.get(roomId);
  if (!room) return;
  socket.leave(roomId);
  const remaining = room.players.filter(p => p.socketId !== socket.id);
  if (remaining.length === 0) {
    rooms.delete(roomId);
    return;
  }
  remaining.forEach(p => io.to(p.socketId).emit('opponentLeft', { roomId }));
  rooms.delete(roomId);
}

// Periodic cleanup of stale rooms (older than 1 hour with no activity).
setInterval(() => {
  const cutoff = Date.now() - 60 * 60 * 1000;
  for (const [rid, room] of rooms.entries()) {
    if (room.lastActiveAt < cutoff) rooms.delete(rid);
  }
}, 5 * 60 * 1000);

server.listen(PORT, () => console.log(`TicTacToe server listening on :${PORT}`));
