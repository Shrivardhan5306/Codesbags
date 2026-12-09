import java.net.*;
import java.util.Scanner;

public class SenderSR {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter number of bits for sequence number (r): ");
        int r = scanner.nextInt();

        int windowSize = (int) Math.pow(2, r - 1);
        System.out.println("Calculated Selective Repeat Window Size: " + windowSize);

        System.out.print("Enter total number of frames to send: ");
        int totalFrames = scanner.nextInt();

        DatagramSocket socket = new DatagramSocket();
        socket.setSoTimeout(2000);
        InetAddress ip = InetAddress.getByName("localhost");

        int base = 0;
        int nextSeqNum = 0;
        boolean[] acked = new boolean[totalFrames];

        while (base < totalFrames) {
            while (nextSeqNum < base + windowSize && nextSeqNum < totalFrames) {
                String message = "Frame:" + nextSeqNum;
                byte[] sendData = message.getBytes();
                socket.send(new DatagramPacket(sendData, sendData.length, ip, 3333));
                System.out.println("Sent Frame " + nextSeqNum);
                nextSeqNum++;
            }

            try {
                byte[] receiveData = new byte[1024];
                DatagramPacket ackPacket = new DatagramPacket(receiveData, receiveData.length);
                socket.receive(ackPacket);

                String ack = new String(ackPacket.getData(), 0, ackPacket.getLength()).trim();
                System.out.println("Received: " + ack);

                if (ack.startsWith("ACK:")) {
                    int ackNum = Integer.parseInt(ack.substring(4));
                    if (ackNum >= base && ackNum < totalFrames) {
                        acked[ackNum] = true;
                    }

                    while (base < totalFrames && acked[base]) {
                        base++;
                    }
                }
            } catch (SocketTimeoutException e) {
                System.out.println("Timeout! Selectively retransmitting unacknowledged frames...");
                for (int i = base; i < nextSeqNum; i++) {
                    if (!acked[i]) {
                        String message = "Frame:" + i;
                        byte[] sendData = message.getBytes();
                        socket.send(new DatagramPacket(sendData, sendData.length, ip, 3333));
                        System.out.println("Resent Frame " + i);
                    }
                }
            }
        }

        System.out.println("All frames sent successfully!");
        socket.close();
        scanner.close();
    }
}
