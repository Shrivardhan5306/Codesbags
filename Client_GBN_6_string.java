
import java.io.*;
import java.net.*;
import java.util.*;

public class Client_GBN_6_string {
    public static String convertToBinary(String input) {
        byte[] bytes = input.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        StringBuilder binary = new StringBuilder();

        for (byte b : bytes) {
            binary.append(String.format("%8s", Integer.toBinaryString(b & 0xFF)).replace(' ', '0'));
        }
        return binary.toString();
    }

    public static void main(String[] args) {
        final String SERVER_IP = "127.0.0.1";
        final int PORT = 5000;
        final int TIMEOUT = 2000;

        Scanner sc = new Scanner(System.in);

        try {
            System.out.println("=================================================");
            System.out.println("          GO-BACK-N (GBN) ARQ CLIENT");
            System.out.println("=================================================");

            System.out.print("Enter number of sequence bits (m): ");
            int m = sc.nextInt();
            sc.nextLine();

            if (m <= 0 || m > 16) {
                System.out.println("Invalid m. Enter a value between 1 and 16.");
                return;
            }

            int seqSpace = 1 << m;
            int windowSize = seqSpace - 1;

            System.out.println("\nSequence Bits (m)      : " + m);
            System.out.println("Sequence Number Space  : 0 to " + (seqSpace - 1));
            System.out.println("Sender Window Size (N) : " + windowSize);

            System.out.print("\nEnter a string to transmit: ");
            String input = sc.nextLine();

            if (input.isEmpty()) {
                System.out.println("Empty string cannot be transmitted.");
                return;
            }

            String binary = convertToBinary(input);

            System.out.println("\nOriginal String: " + input);
            System.out.println("Binary Data: " + binary);

            // Divide binary data into 8-bit frames
            int totalFrames = binary.length() / 8;
            String[] frames = new String[totalFrames + 1];

            System.out.println("\n---------------- FRAME DIVISION ----------------");

            for (int i = 1; i <= totalFrames; i++) {
                frames[i] = binary.substring((i - 1) * 8, i * 8);
                System.out.println("Frame " + i + ": " + frames[i]);
            }

            System.out.println("-------------------------------------------------");

            System.out.println("\nConnecting to server...");
            try (Socket socket = new Socket(SERVER_IP, PORT)) {
                socket.setSoTimeout(TIMEOUT);

                System.out.println("Connected to server successfully!\n");

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                // Send configuration
                out.println("GBN:CONFIG:" + m + ":" + totalFrames);

                int base = 1;
                int nextSeqNum = 1;

                while (base <= totalFrames) {
                    // Send all frames within the window
                    while (nextSeqNum < base + windowSize && nextSeqNum <= totalFrames) {
                        int seqNo = (nextSeqNum - 1) % seqSpace;

                        String frameMsg = "GBN:FRAME:" + nextSeqNum + ":" + seqNo + ":" + frames[nextSeqNum];

                        System.out.println("\n[SENDER] Sending Frame " + nextSeqNum);
                        System.out.println("[SENDER] Sequence Number: " + seqNo);
                        System.out.println("[SENDER] Binary Data: " + frames[nextSeqNum]);

                        out.println(frameMsg);
                        nextSeqNum++;
                        Thread.sleep(200);
                    }

                    int currentWindowEnd = Math.min(base + windowSize - 1, totalFrames);

                    System.out.println("\n>>> Current Window: [" + base + " to " + currentWindowEnd + "]");
                    System.out.println(">>> Base: " + base + " | Next to Send: " + nextSeqNum);
                    System.out.println(">>> Waiting for ACK for Frame " + base);

                    try {
                        String response = in.readLine();

                        if (response == null) {
                            throw new IOException("Server disconnected");
                        }

                        if (response.startsWith("GBN:ACK:")) {
                            String[] parts = response.split(":");
                            int nextExpectedSeq = Integer.parseInt(parts[2]);
                            int lastAckedFrame = Integer.parseInt(parts[3]);

                            System.out.println("\n[ACK RECEIVED] " + response);
                            System.out.println("Cumulative ACK up to Frame " + lastAckedFrame);
                            System.out.println("Next Expected Sequence Number: " + nextExpectedSeq);

                            if (lastAckedFrame >= base && lastAckedFrame < nextSeqNum) {
                                int oldBase = base;
                                base = lastAckedFrame + 1;
                                System.out.println(">>> Window SLID from " + oldBase + " to " + base);
                            }
                        }

                    } catch (SocketTimeoutException e) {
                        System.out.println("\n!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
                        System.out.println("                 TIMER TIMEOUT!");
                        System.out.println("ACK for Base Frame " + base + " not received.");
                        System.out.println("Go-Back-N: Retransmitting frames from " + base + " to " + (nextSeqNum - 1));
                        System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");

                        // Retransmit all unacknowledged frames
                        nextSeqNum = base;
                    }
                }

                // Transmission completed
                out.println("END");

                System.out.println("\n=================================================");
                System.out.println("All " + totalFrames + " frames acknowledged successfully.");
                System.out.println("Original String: " + input);
                System.out.println("=================================================");
            }

        } catch (ConnectException e) {
            System.out.println("Could not connect to server. Start the server first.");
        } catch (Exception e) {
            System.out.println("Client Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            sc.close();
        }
    }
}
