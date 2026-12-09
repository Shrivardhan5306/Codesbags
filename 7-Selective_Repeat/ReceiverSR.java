import java.net.*;
import java.util.Random;

public class ReceiverSR {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(3333);
        int base = 0;
        boolean[] received = new boolean[1000];
        Random rand = new Random();

        System.out.println("Selective Repeat Receiver is running...");

        while (true) {
            byte[] receiveData = new byte[1024];
            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
            socket.receive(receivePacket);

            String data = new String(receivePacket.getData(), 0, receivePacket.getLength());
            InetAddress ip = receivePacket.getAddress();
            int port = receivePacket.getPort();

            String[] parts = data.split(":");
            if (parts.length == 2 && parts[0].equals("Frame")) {
                int receivedSeq = Integer.parseInt(parts[1].trim());
                System.out.println("\nArrived: Frame " + receivedSeq);

                // 30% chance to drop the packet
                if (rand.nextInt(10) < 3) {
                    System.out.println("Simulated Drop for Frame " + receivedSeq);
                    continue;
                }

                String ackMsg = "ACK:" + receivedSeq;
                socket.send(new DatagramPacket(ackMsg.getBytes(), ackMsg.length(), ip, port));

                if (receivedSeq >= base) {
                    received[receivedSeq] = true;
                    System.out.println("Accepted & Buffered Frame " + receivedSeq + ". Sent " + ackMsg);

                    while (received[base]) {
                        System.out.println("--> Delivering Frame " + base + " to Application Layer.");
                        base++;
                    }
                } else {
                    System.out.println("Duplicate/Old Frame " + receivedSeq + ". Resent " + ackMsg);
                }
            }
        }
    }
}
