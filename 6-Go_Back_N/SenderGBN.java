import java.net.*;
import java.io.*;
import java.util.Scanner;

public class SenderGBN {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        
        System.out.print("Enter number of bits for sequence number (r): ");
        int r = scanner.nextInt();
        
        int windowSize = (int) Math.pow(2, r) - 1;
        
        int ASN = (int) Math.pow(2, r); 
        
        System.out.println("Calculated Window Size: " + windowSize);
        System.out.println("Available Sequence Numbers (0 to " + (ASN - 1) + ")");
        
        System.out.print("Enter total number of frames to send: ");
        int totalFrames = scanner.nextInt();
        
        Socket socket = new Socket("localhost", 3333);
        socket.setSoTimeout(2000); 
        
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        DataInputStream in = new DataInputStream(socket.getInputStream());

        int base = 0;
        int nextSeqNum = 0;

        while (base < totalFrames) {
            while (nextSeqNum < base + windowSize && nextSeqNum < totalFrames) {
                int seqNo = nextSeqNum % ASN; 
                
                String message = "Frame:" + nextSeqNum + ":" + seqNo;
                out.writeUTF(message);
                System.out.println("Sent Frame " + nextSeqNum + " (SeqNo: " + seqNo + ")");
                nextSeqNum++;
            }

            try {
                String ack = in.readUTF(); 
                System.out.println("Received: " + ack);

                if (ack.startsWith("ACK:")) {
                    String[] parts = ack.split(":");
                    int ackNum = Integer.parseInt(parts[1]);  

                    if (ackNum >= base) {
                        base = ackNum + 1;
                    }
                }
            } catch (SocketTimeoutException e) {
                System.out.println("Timeout! Retransmitting window starting from Frame " + base + " (SeqNo: " + (base % ASN) + ")");
                nextSeqNum = base; 
            }
        }
        
        System.out.println("All frames sent successfully!");
        socket.close();
        scanner.close();
    }
}