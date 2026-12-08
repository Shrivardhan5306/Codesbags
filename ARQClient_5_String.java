import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ARQClient_5_String {
    public static String convertToBinary(String input) {
        byte[] bytes = input.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        StringBuilder binary = new StringBuilder();
        for (byte b : bytes) {
            binary.append(String.format("%8s", Integer.toBinaryString(b & 0xFF)).replace(' ', '0'));
        }
        return binary.toString();
    }

    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 5002;
        Scanner sc = new Scanner(System.in);

        try (Socket socket = new Socket(hostname, port)) {
            System.out.println("=== ARQ Client (Sender) Connected ===");
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

            System.out.print("\nEnter a string: ");
            String input = sc.nextLine();
            String binary = convertToBinary(input);

            System.out.println("\nOriginal String: " + input);
            System.out.println("Binary Data: " + binary);

            int totalBytes = binary.length() / 8;
            int bytesPerFrame = (totalBytes + 2) / 3;
            String[] frames = new String[3];

            for (int i = 0; i < 3; i++) {
                int startByte = Math.min(i * bytesPerFrame, totalBytes);
                int endByte = Math.min((i + 1) * bytesPerFrame, totalBytes);
                frames[i] = binary.substring(startByte * 8, endByte * 8);
            }

            int seqNum = 0;

            for (int i = 0; i < 3; i++) {
                String frameLabel = "Frame_" + i;
                String data = frames[i];

                System.out.println("\n================================");
                System.out.println("Frame: " + frameLabel);
                System.out.println("Binary Data: " + data);

                boolean ackReceived = false;
                int transmitCount = 1;

                while (!ackReceived) {
                    socket.setSoTimeout(3000);

                    if (i == 2 && transmitCount == 1) {
                        System.out.println("\n[CASE 3] Frame_2 lost");
                        System.out.println("[SENDER] Frame_2 is not sent");
                    } else {
                        if (i == 0) {
                            System.out.println("\n[CASE 1] Sending Frame_0");
                        } else if (i == 1 && transmitCount == 1) {
                            System.out.println("\n[CASE 2] Sending Frame_1");
                        } else if (i == 1) {
                            System.out.println("\n[CASE 2] Retransmitting Frame_1");
                        } else {
                            System.out.println("\n[CASE 3] Retransmitting Frame_2");
                        }

                        System.out.println("[SENDER] Sequence Number: " + seqNum);
                        System.out.println("[SENDER] Data: " + data);
                        String packet = seqNum + ":" + frameLabel + ":" + data;
                        writer.println(packet);
                    }

                    try {
                        String response = reader.readLine();
                        if (response == null) {
                            throw new IOException("Server disconnected");
                        }

                        int ackNum = Integer.parseInt(response.trim());
                        System.out.println("[SENDER] Received ACK: " + ackNum);

                        if (ackNum == seqNum) {
                            System.out.println("[SENDER] Correct ACK received");

                            if (i == 0) {
                                System.out.println("[CASE 1] Normal transmission successful");
                            } else if (i == 1) {
                                System.out.println("[CASE 2] ACK received after retransmission");
                            } else {
                                System.out.println("[CASE 3] Frame_2 received successfully");
                            }

                            ackReceived = true;
                            seqNum = 1 - seqNum;
                        } else {
                            System.out.println("[SENDER] Incorrect ACK - Waiting for timeout");
                        }
                    } catch (SocketTimeoutException e) {
                        if (i == 1) {
                            System.out.println("[CASE 2] ACK lost - TIMEOUT");
                            System.out.println("[SENDER] Retransmitting Frame_1");
                        } else if (i == 2) {
                            System.out.println("[CASE 3] TIMEOUT - Retransmitting Frame_2");
                        }
                        transmitCount++;
                    }
                }
            }

            System.out.println("\n================================");
            System.out.println("=== All 3 Cases Completed ===");
            System.out.println("Original String: " + input);
        } catch (IOException e) {
            System.err.println("Client Error: " + e.getMessage());
        }
        sc.close();
    }
}
