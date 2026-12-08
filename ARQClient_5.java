import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ARQClient_5 {
    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 5002;
        Scanner sc = new Scanner(System.in);

        try (Socket socket = new Socket(hostname, port)) {
            System.out.println("=== ARQ Client (Sender) Connected ===\n");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(
                    socket.getOutputStream(), true);

            int seqNum = 0;

            // Frame 0 - Case 1: Normal Transmission
            System.out.print("Enter data for Frame_0: ");
            String data0 = sc.nextLine();
            boolean ackReceived = false;
            int transmitCount = 1;

            while (!ackReceived) {
                String packet = seqNum + ":Frame_0:" + data0;
                System.out.println("\n[CASE 1] Sending Frame_0");
                System.out.println("[SENDER] Sequence Number: " + seqNum);
                System.out.println("[SENDER] Data: " + data0);
                writer.println(packet);

                socket.setSoTimeout(5000);
                try {
                    int ackNum = Integer.parseInt(reader.readLine().trim());
                    System.out.println("[SENDER] Received ACK: " + ackNum);
                    if (ackNum == seqNum) {
                        System.out.println("[CASE 1] Normal transmission successful");
                        ackReceived = true;
                        seqNum = 1 - seqNum;
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("[SENDER] TIMEOUT - Retransmitting Frame_0");
                    transmitCount++;
                }
            }

            // Frame 1 - Case 2: Lost ACK
            System.out.print("\nEnter data for Frame_1: ");
            String data1 = sc.nextLine();
            ackReceived = false;
            transmitCount = 1;

            while (!ackReceived) {
                String dataToSend = data1;
                if (transmitCount > 1) {
                    dataToSend = "DUPLICATE";
                }
                String packet = seqNum + ":Frame_1:" + dataToSend;
                System.out.println("\n[CASE 2] Sending Frame_1");
                System.out.println("[SENDER] Sequence Number: " + seqNum);
                System.out.println("[SENDER] Data: " + data1);
                writer.println(packet);

                socket.setSoTimeout(5000);
                try {
                    int ackNum = Integer.parseInt(reader.readLine().trim());
                    System.out.println("[SENDER] Received ACK: " + ackNum);
                    if (ackNum == seqNum) {
                        System.out.println("[CASE 2] ACK received after retransmission");
                        ackReceived = true;
                        seqNum = 1 - seqNum;
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("[CASE 2] ACK lost - TIMEOUT");
                    System.out.println("[SENDER] Retransmitting Frame_1");
                    transmitCount++;
                }
            }

            // Frame 2 - Case 3: Lost Frame
            System.out.print("\nEnter data for Frame_2: ");
            String data2 = sc.nextLine();
            ackReceived = false;
            boolean frameDropped = false;
            transmitCount = 1;

            while (!ackReceived) {
                String packet = seqNum + ":Frame_2:" + data2;
                if (!frameDropped) {
                    System.out.println("\n[CASE 3] Frame_2 lost");
                    System.out.println("[SENDER] Frame_2 is not sent");
                    frameDropped = true;
                } else {
                    System.out.println("\n[CASE 3] Retransmitting Frame_2");
                    System.out.println("[SENDER] Sequence Number: " + seqNum);
                    System.out.println("[SENDER] Data: " + data2);
                    writer.println(packet);
                }

                socket.setSoTimeout(5000);
                try {
                    int ackNum = Integer.parseInt(reader.readLine().trim());
                    System.out.println("[SENDER] Received ACK: " + ackNum);
                    if (ackNum == seqNum) {
                        System.out.println("[CASE 3] Frame_2 received successfully");
                        ackReceived = true;
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("[CASE 3] TIMEOUT - Retransmitting Frame_2");
                    transmitCount++;
                }
            }

            System.out.println("\n=== All 3 Cases Completed ===");
        } catch (IOException e) {
            System.err.println("Client Error: " + e.getMessage());
        }
        sc.close();
    }
}
