import java.io.*;
import java.net.*;

public class ARQServer_5 {
    public static void main(String[] args) {
        int port = 5002;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("=== ARQ Server (Receiver) Started ===");
            System.out.println("Listening on port " + port + "...\n");

            Socket socket = serverSocket.accept();
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(
                    socket.getOutputStream(), true);

            int expectedSeqNum = 0;
            String inputLine;

            while ((inputLine = reader.readLine()) != null) {
                String[] parts = inputLine.split(":", 3);
                int recvSeqNum = Integer.parseInt(parts[0]);
                String frameLabel = parts[1];
                String data = parts[2];

                System.out.println("\n[RECEIVER] Received: " + frameLabel);
                System.out.println("[RECEIVER] Sequence Number: " + recvSeqNum);
                System.out.println("[RECEIVER] Data: " + data);

                // Case 2 - Drop first ACK of Frame 1
                if (frameLabel.equals("Frame_1") && recvSeqNum == expectedSeqNum && !data.equals("DUPLICATE")) {
                    System.out.println("[CASE 2] Frame_1 received");
                    System.out.println("[CASE 2] ACK " + recvSeqNum + " intentionally lost");
                    continue;
                }

                if (recvSeqNum == expectedSeqNum) {
                    System.out.println("[RECEIVER] Correct sequence number");
                    writer.println(recvSeqNum);
                    System.out.println("[RECEIVER] Sending ACK " + recvSeqNum);
                    expectedSeqNum = 1 - expectedSeqNum;
                } else {
                    System.out.println("[RECEIVER] Duplicate frame detected");
                    int lastValidAck = 1 - expectedSeqNum;
                    writer.println(lastValidAck);
                    System.out.println("[RECEIVER] Resending ACK " + lastValidAck);
                }
                System.out.println("----------------------------------------");
            }
        } catch (IOException e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }
}
