
package com.aamir.cache;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class CacheClient {

    public static void main(String[] args) {

        System.out.println("Connecting to AamirCache...");

        try (
                Socket socket = new Socket("localhost", 6379);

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
                );

                BufferedReader keyboard = new BufferedReader(
                        new InputStreamReader(System.in)
                )
        ) {

            System.out.println("Server: " + input.readLine());
            System.out.println("Connected! Type commands or QUIT to exit.");

            while (true) {

                System.out.print("AamirCache> ");

                String command = keyboard.readLine();

                if (command == null) {
                    break;
                }

                output.println(command);

                String response = input.readLine();

                if (response == null) {
                    System.out.println("Server disconnected.");
                    break;
                }

                System.out.println("(server) " + response);

                if (command.trim().equalsIgnoreCase("QUIT")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println(
                    "Client error: " + e.getMessage()
            );
        }

        System.out.println("Client closed.");
    }
}
