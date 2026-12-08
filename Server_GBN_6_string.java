
import java.io.*;
import java.net.*;
import java.util.Random;

public class Server_GBN_6_string {
    public static String convertToString(String binary) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (int i = 0; i + 8 <= binary.length(); i += 8) {
            int value = Integer.parseInt(binary.substring(i, i + 8), 2);
            output.write(value);
        }
        return new String(output.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {
        final int PORT = 5000;

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("=================================================");
            System.out.println("          GO-BACK-N (GBN) ARQ SERVER");
            System.out.println("=================================================");
            System.out.println("Server started... Listening on port: " + PORT);
            System.out.println("Waiting for client connection...\n");

            try (Socket socket = serverSocket.accept()) {
                System.out.println("Client connected: " + socket.getInetAddress() + "\n");

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                Random random = new Random();

                int m = 0, totalFrames = 0, seqSpace = 0, windowSize = 0;
                int expectedFrame = 1, lastAckedFrame = 0;
                String[] receivedFrames = null;

                while (true) {
                    String message = in.readLine();

                    if (message == null || message.equals("END")) {
                        if (receivedFrames != null) {
                            StringBuilder completeBinary = new StringBuilder();
                            for (int i = 1; i <= totalFrames; i++) {
                                if (receivedFrames[i] == null) {
                                    throw new IOException("Missing Frame " + i);
                                }
                                completeBinary.append(receivedFrames[i]);
                            }

                            String finalBinary = completeBinary.toString();
                            String finalString = convertToString(finalBinary);

                            System.out.println("\n=================================================");
                            System.out.println("         ALL FRAMES RECEIVED SUCCESSFULLY");
                            System.out.println("=================================================");
                            System.out.println("Received Binary: " + finalBinary);
                            System.out.println("Reconstructed String: " + finalString);
                            System.out.println("=================================================");
                        }
                        System.out.println("Transmission completed!");
                        break;
                    }

                    if (message.startsWith("GBN:CONFIG:")) {
                        String[] parts = message.split(":");
                        m = Integer.parseInt(parts[2]);
                        totalFrames = Integer.parseInt(parts[3]);

                        seqSpace = 1 << m;
                        windowSize = seqSpace - 1;
                        receivedFrames = new String[totalFrames + 1];

                        System.out.println("----------------- CONFIGURATION -----------------");
                        System.out.println("Sequence Bits (m)     : " + m);
                        System.out.println("Sequence Number Space : 0 to " + (seqSpace - 1));
                        System.out.println("Sender Window Size (N): " + windowSize);
                        System.out.println("Receiver Window Size  : 1");
                        System.out.println("Total Expected Frames : " + totalFrames);
                        System.out.println("-------------------------------------------------\n");
                        continue;
                    }

                    if (message.startsWith("GBN:FRAME:")) {
                        String[] parts = message.split(":", 5);

                        if (parts.length != 5 || receivedFrames == null) {
                            System.out.println("Invalid frame: " + message);
                            continue;
                        }

                        int frameNumber = Integer.parseInt(parts[2]);
                        int seqNo = Integer.parseInt(parts[3]);
                        String binaryData = parts[4];

                        if (frameNumber < 1 || frameNumber > totalFrames) {
                            System.out.println("Invalid frame number: " + frameNumber);
                            continue;
                        }

                        int expectedSeq = (expectedFrame - 1) % seqSpace;

                        System.out.println("\n-------------------------------------------------");
                        System.out.println("Received: Frame " + frameNumber + " (Seq No: " + seqNo + ")");
                        System.out.println("Binary Data: " + binaryData);
                        System.out.println("Expected: Frame " + expectedFrame + " (Seq No: " + expectedSeq);

                        Thread.sleep(300);

                        // Simulate frame loss (25%)
                        if (random.nextInt(100) < 25) {
                            System.out.println("!!! [SIMULATION] Frame " + frameNumber + " LOST !!!");
                            System.out.println("No ACK sent. Sender will timeout.");
                            continue;
                        }

                        if (frameNumber == expectedFrame && seqNo == expectedSeq) {
                            System.out.println("-> Frame " + frameNumber + " ACCEPTED!");
                            receivedFrames[frameNumber] = binaryData;
                            lastAckedFrame = expectedFrame;
                            expectedFrame++;

                            int nextExpectedSeq = (expectedFrame - 1) % seqSpace;

                            // Simulate ACK loss (15%)
                            if (random.nextInt(100) < 15) {
                                System.out.println("!!! [SIMULATION] ACK for Frame " + frameNumber + " LOST !!!");
                                continue;
                            }

                            String ackMsg = "GBN:ACK:" + nextExpectedSeq + ":" + lastAckedFrame;
                            System.out.println("Sending Cumulative ACK for Frame " + lastAckedFrame);
                            out.println(ackMsg);

                        } else {
                            System.out.println("-> Out-of-order or duplicate frame!");
                            System.out.println("-> Discarding Frame " + frameNumber);

                            if (lastAckedFrame > 0) {
                                int nextExpectedSeq = (expectedFrame - 1) % seqSpace;
                                String ackMsg = "GBN:ACK:" + nextExpectedSeq + ":" + lastAckedFrame;
                                System.out.println("Resending ACK for Frame " + lastAckedFrame);
                                out.println(ackMsg);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Server Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
