import java.io.*;
import java.net.*;
import java.util.Scanner;

public class SenderARQ {
    public static void main(String[] args) throws Exception {
        // 1. Connect to the Receiver via TCP Socket
        Socket socket = new Socket("localhost", 3333);

        // Set a timeout. If in.readLine() waits longer than this, it throws an error.
        socket.setSoTimeout(20000);
        System.out.println("Stop-and-Wait ARQ Sender (TCP) Started.");

        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        Scanner scanner = new Scanner(System.in);

        int seq = 0; // 1-bit sequence number (Strictly 0 or 1)

        while (true) {
            System.out.print("\nPress Enter to transmit Frame " + seq + ": ");
            scanner.nextLine();

            boolean ackReceived = false;

            // Keep looping and retransmitting until we successfully get an ACK
            while (!ackReceived) {
                String message = "Frame:" + seq;
                out.println(message); // Send over TCP
                System.out.println("[->] Sent Frame " + seq);

                try {
                    // This line will freeze until the timeout waiting for the ACK
                    String ack = in.readLine();
                    if (ack == null) {
                        break; // Connection was closed
                    }
                    System.out.println("[<-] Received: " + ack);

                    // The ACK number should be the NEXT frame the receiver expects (1 - seq)
                    int expectedAck = 1 - seq;

                    if (ack.equals("ACK:" + expectedAck)) {
                        System.out.println("[+] Transmission successful. Moving to next frame.");
                        seq = expectedAck; // Toggle sequence between 0 and 1
                        ackReceived = true; // Break the loop so we can send the next frame
                    } else {
                        System.out.println("[-] Incorrect ACK received. Waiting for timeout...");
                    }
                } catch (SocketTimeoutException e) {
                    // The timer expired because you typed '0' on the receiver side!
                    System.out.println("[!] Timeout! Retransmitting Frame " + seq + "...");
                }
            }
        }
    }
}
