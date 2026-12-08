
import java.io.*;
import java.net.*;

public class ARQServer_5_String {
    public static String convertToString(String binary) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (int i = 0; i + 8 <= binary.length(); i += 8) {
            String byteString = binary.substring(i, i + 8);
            int charCode = Integer.parseInt(byteString, 2);
            output.write(charCode);
        }
        return new String(output.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {
        int port = 5002;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("=== ARQ Server (Receiver) Started ===");
            System.out.println("Listening on port " + port + "...\n");
            try (Socket socket = serverSocket.accept()) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                int expectedSeqNum = 0;
                boolean ackDropped = false;
                String[] receivedFrames = new String[3];
                boolean[] frameReceived = new boolean[3];
                String inputLine;

                while ((inputLine = reader.readLine()) != null) {
                    String[] parts = inputLine.split(":", 3);
                    int recvSeqNum = Integer.parseInt(parts[0]);
                    String frameLabel = parts[1];
                    String data = parts[2];
                    int frameIndex = Integer.parseInt(frameLabel.substring(6));

                    System.out.println("\n[RECEIVER] Received: " + frameLabel);
                    System.out.println("[RECEIVER] Sequence Number: " + recvSeqNum);
                    System.out.println("[RECEIVER] Binary Data: " + data);

                    if (recvSeqNum == expectedSeqNum) {
                        System.out.println("[RECEIVER] Correct sequence number");
                        receivedFrames[frameIndex] = data;
                        frameReceived[frameIndex] = true;
                        expectedSeqNum = 1 - expectedSeqNum;

                        if (frameLabel.equals("Frame_1") && !ackDropped) {
                            System.out.println("\n[CASE 2] Frame_1 received");
                            System.out.println("[CASE 2] ACK " + recvSeqNum + " intentionally lost");
                            ackDropped = true;
                            continue;
                        }

                        writer.println(recvSeqNum);
                        System.out.println("[RECEIVER] Sending ACK " + recvSeqNum);
                    } else {
                        System.out.println("[RECEIVER] Duplicate frame detected");
                        int lastValidAck = 1 - expectedSeqNum;
                        writer.println(lastValidAck);
                        System.out.println("[RECEIVER] Resending ACK " + lastValidAck);
                    }

                    System.out.println("----------------------------------------");

                    if (frameReceived[0] && frameReceived[1] && frameReceived[2]) {
                        System.out.println("\n=== All Frames Received ===");
                        StringBuilder completeBinary = new StringBuilder();
                        for (int i = 0; i < 3; i++) {
                            completeBinary.append(receivedFrames[i]);
                        }
                        String finalBinary = completeBinary.toString();
                        System.out.println("\nReceived Binary: " + finalBinary);
                        String finalString = convertToString(finalBinary);
                        System.out.println("Reconstructed String: " + finalString);
                        System.out.println("\n=== Data Transmission Completed ===");
                        break;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }
}
