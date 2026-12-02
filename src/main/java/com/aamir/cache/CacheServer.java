package com.aamir.cache;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class CacheServer {

    private static final int PORT = 6379;

    public static void main(String[] args) {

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

                handleClient(clientSocket);
            }

        } catch (IOException e) {
            System.out.println(
                    "Server error: " + e.getMessage()
            );
        }
    }

    private static void handleClient(Socket clientSocket)
            throws IOException {

        try (
                Socket socket = clientSocket;

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                PrintWriter output = new PrintWriter(
                        socket.getOutputStream(), true
                )
        ) {

            output.println("Welcome to AamirCache!");

            String message;

            while ((message = input.readLine()) != null) {

                System.out.println("Client says: " + message);

                output.println("Received: " + message);
            }

        }

        System.out.println("Client disconnected.");
    }
}