
package com.aamir.cache;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CacheServer {

    private static final int PORT = 6379;
    private static final int THREAD_POOL_SIZE = 10;

    public static void main(String[] args) {

        Cache cache = new Cache();

        ExecutorService clientPool =
                Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        System.out.println("Starting AamirCache server...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println(
                    "AamirCache is listening on port " + PORT
            );

            System.out.println(
                    "Worker thread pool size: " + THREAD_POOL_SIZE
            );

            while (true) {

                Socket clientSocket = serverSocket.accept();

                System.out.println(
                        "Client connected: "
                                + clientSocket.getInetAddress()
                );

                clientPool.submit(
                        () -> handleClient(clientSocket, cache)
                );
            }

        } catch (IOException e) {

            System.out.println(
                    "Server error: " + e.getMessage()
            );

        } finally {

            clientPool.shutdown();
        }
    }

    private static void handleClient(
            Socket clientSocket,
            Cache cache
    ) {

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

                System.out.println(
                        Thread.currentThread().getName()
                                + " received: " + message
                );

                String response = handler.execute(message);

                output.println(response);

                if (message.trim().equalsIgnoreCase("QUIT")) {
                    break;
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Client connection error: " + e.getMessage()
            );

        }

        System.out.println("Client disconnected.");
    }
}
