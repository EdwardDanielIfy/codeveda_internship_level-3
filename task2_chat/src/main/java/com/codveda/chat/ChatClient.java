package com.codveda.chat;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

/**
 * Chat Client — connects to ChatServer on port 9090.
 * Uses two threads:
 *   1. Main thread — reads user input and sends to server.
 *   2. Listener thread — reads incoming messages from server and prints them.
 */
public class ChatClient {

    private static final String HOST = "localhost";
    private static final int    PORT = 9090;

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║           Chat Client                ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println("Connecting to " + HOST + ":" + PORT + "...\n");

        try (
            Socket socket = new Socket(HOST, PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);
        ) {
            System.out.println("Connected! Type /quit to exit. Type /users to see online count.\n");

            // Listener thread — receives server messages
            Thread listener = new Thread(() -> {
                try (BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()))) {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println(serverMessage);
                    }
                } catch (IOException e) {
                    System.out.println("Connection to server lost.");
                }
            });
            listener.setDaemon(true);
            listener.start();

            // Main thread — sends user input
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                out.println(line);
                if (line.equalsIgnoreCase("/quit")) {
                    System.out.println("Disconnecting...");
                    break;
                }
            }

        } catch (IOException e) {
            System.err.println("Could not connect to server: " + e.getMessage());
            System.err.println("Make sure ChatServer is running first.");
        }
    }
}
