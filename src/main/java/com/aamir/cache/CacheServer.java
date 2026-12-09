
package com.aamir.cache;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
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
        RespParser parser = new RespParser();

        try (
                Socket socket = clientSocket;
                InputStream input = socket.getInputStream();
                OutputStream output = socket.getOutputStream()
        ) {

            while (true) {

                List<String> command;

                try {
                    command = parser.readCommand(input);
                } catch (IOException e) {

                    output.write(
                            RespSerializer.error(
                                    "ERR Invalid protocol message"
                            )
                    );
                    output.flush();

                    break;
                }

                if (command == null) {
                    break;
                }

                System.out.println(
                        Thread.currentThread().getName()
                                + " received: " + command
                );

                byte[] response = handler.execute(command);

                output.write(response);
                output.flush();

                if (command.get(0).equalsIgnoreCase("QUIT")) {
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
