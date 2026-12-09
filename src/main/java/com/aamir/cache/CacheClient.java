
package com.aamir.cache;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CacheClient {

    public static void main(String[] args) {

        System.out.println("Connecting to AamirCache...");

        RespParser parser = new RespParser();

        try (
                Socket socket = new Socket("localhost", 6379);

                InputStream input = socket.getInputStream();
                OutputStream output = socket.getOutputStream();

                BufferedReader keyboard = new BufferedReader(
                        new InputStreamReader(
                                System.in,
                                StandardCharsets.UTF_8
                        )
                )
        ) {

            System.out.println(
                    "Connected! Type commands or QUIT to exit."
            );

            while (true) {

                System.out.print("AamirCache> ");

                String command = keyboard.readLine();

                if (command == null) {
                    break;
                }

                if (command.trim().isEmpty()) {
                    continue;
                }

                List<String> arguments =
                        parseCommand(command);

                output.write(RespSerializer.array(arguments));
                output.flush();

                String response = parser.readResponse(input);

                if (response == null) {
                    System.out.println("Server disconnected.");
                    break;
                }

                System.out.println("(server) " + response);

                if (arguments.get(0).equalsIgnoreCase("QUIT")) {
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

    private static List<String> parseCommand(String command) {

        String[] parts = command.trim().split("\\s+", 3);

        return new ArrayList<>(Arrays.asList(parts));
    }
}
