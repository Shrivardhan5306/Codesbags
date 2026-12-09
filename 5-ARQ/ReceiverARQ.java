import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ReceiverARQ {
    public static void main(String[] args) throws Exception {
        // 1. Open the TCP Server Port and wait for the Sender to connect
        ServerSocket serverSocket = new ServerSocket(3333);
        System.out.println("Stop-and-Wait ARQ Receiver (TCP) Started. Waiting for sender...");

        Socket socket = serverSocket.accept();
        System.out.println("Sender connected!");

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        Scanner scanner = new Scanner(System.in);

        int expectedSeq = 0; // The frame we are currently waiting for (0 or 1)

        while (true) {
            // Wait for the sender to push a frame
            String data = in.readLine();
            if (data == null) {
                break;
            }

            String[] parts = data.split(":");
            if (parts.length == 2 && parts[0].equals("Frame")) {
                int receivedSeq = Integer.parseInt(parts[1].trim());
                System.out.println("\n[<-] Arrived: Frame " + receivedSeq);

                // Manual Flow Control for Lab Demonstration
                System.out.print("Action [1 = Accept & Send ACK, 0 = Drop Data (Simulate Loss)]: ");
                int action = scanner.nextInt();

                if (action == 0) {
                    // Do nothing! By skipping out.println(), the Sender's 6-second timer will expire.
                    System.out.println("[!] Manually Dropped Frame " + receivedSeq + " (Sender )");
                    continue;
                }

                if (action == 1) {
                    if (receivedSeq == expectedSeq) {
                        System.out.println("[+] Valid Frame " + receivedSeq + " accepted.");
                        expectedSeq = 1 - expectedSeq; // Toggle expected sequence to the next bit
                    } else {
                        // Prove to the teacher that the same frame isn't processed twice
                        System.out.println("[-] Duplicate Frame " + receivedSeq + " detected! Discarding payload.");
                    }

                    // Always send an Application-Level ACK for the frame we expect NEXT
                    String ackMsg = "ACK:" + expectedSeq;
                    out.println(ackMsg);
                    System.out.println("[->] Sent " + ackMsg);
                }
            }
        }
    }
}
