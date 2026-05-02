# Level 3 Task 2: Multithreaded Chat Application

## How to Run

### Step 1 — Compile both files
```bash
javac src/main/java/com/codveda/chat/*.java -d out/
```

### Step 2 — Start the server (in one terminal)
```bash
java -cp out/ com.codveda.chat.ChatServer
```

### Step 3 — Start clients (in separate terminals — open as many as you want)
```bash
java -cp out/ com.codveda.chat.ChatClient
```

### Commands
- `/quit` — disconnect from the chat
- `/users` — see how many users are online

## Features
- Server manages one thread per client using Java Sockets
- Messages from one client broadcast to ALL other clients
- Join/leave notifications sent to everyone
- Usernames set on connection
- Clean disconnect handling
