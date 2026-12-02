
package com.aamir.cache;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class CacheServer {

    private static final int PORT = 6379;

    public static void main(String[] args) {

        Cache cache = new Cache();

        System.out.println("Starting AamirCache server...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println(
                    "AamirCache is listening on port " + PORT
            );

            while (true) {

                Socket clientSocket = serverSocket.accept();

                System.out.println(
                        "Client connected: "
                                + clientSocket.getInetAddress()
                );

                handleClient(clientSocket, cache);
            }

        } catch (IOException e) {
            System.out.println(
                    "Server error: " + e.getMessage()
            );
        }
    }

    private static void handleClient(
            Socket clientSocket,
            Cache cache
    ) throws IOException {

        CommandHandler handler = new CommandHandler(cache);

        try (
                Socket socket = clientSocket;

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream(),
                                StandardCharsets.UTF_8
                        )
                );

                PrintWriter output = new PrintWriter(
                        socket.getOutputStream(),
                        true,
                        StandardCharsets.UTF_8
                )
        ) {

            output.println("Welcome to AamirCache!");

            String message;

            while ((message = input.readLine()) != null) {

                System.out.println("Client command: " + message);

                String response = handler.execute(message);

                output.println(response);

                if (message.trim().equalsIgnoreCase("QUIT")) {
                    break;
                }
            }

        }

        System.out.println("Client disconnected.");
    }
}
