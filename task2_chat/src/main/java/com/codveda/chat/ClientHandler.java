package com.codveda.chat;

import java.io.*;
import java.net.Socket;
import java.util.Set;

/**
 * Handles a single connected client in its own thread.
 * Reads messages from the client and broadcasts them to others.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Set<ClientHandler> clients;
    private PrintWriter out;
    private String username;

    public ClientHandler(Socket socket, Set<ClientHandler> clients) {
        this.socket  = socket;
        this.clients = clients;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
        ) {
            out = new PrintWriter(socket.getOutputStream(), true);

            // First message from client is always the username
            out.println("SERVER: Enter your username:");
            username = in.readLine();
            if (username == null || username.isBlank()) {
                username = "Anonymous";
            }
            username = username.trim();

            System.out.println("[SERVER] " + username + " joined the chat.");
            ChatServer.broadcastAll("── " + username + " has joined the chat. (" +
                    ChatServer.getClientCount() + " online) ──");

            String message;
            while ((message = in.readLine()) != null) {
                if (message.equalsIgnoreCase("/quit")) {
                    break;
                }
                if (message.equalsIgnoreCase("/users")) {
                    sendMessage("SERVER: " + ChatServer.getClientCount() + " user(s) online.");
                    continue;
                }
                String formatted = "[" + username + "]: " + message;
                System.out.println(formatted);
                ChatServer.broadcast(formatted, this);
            }

        } catch (IOException e) {
            System.out.println("[SERVER] " + (username != null ? username : "A user") +
                    " disconnected: " + e.getMessage());
        } finally {
            ChatServer.removeClient(this);
            if (username != null) {
                ChatServer.broadcastAll("── " + username + " has left the chat. (" +
                        ChatServer.getClientCount() + " online) ──");
            }
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    public void sendMessage(String message) {
        if (out != null) out.println(message);
    }

    public String getUsername() { return username; }
}
