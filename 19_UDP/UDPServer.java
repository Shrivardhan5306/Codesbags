import java.net.*;
import java.io.*;
import java.util.*;

public class UDPServer {

    static DatagramSocket socket;
    static Map<String, InetSocketAddress> clients =
            new HashMap<>();

    public static void main(String[] args) throws Exception {

        socket = new DatagramSocket(5000);

        System.out.println("UDP Chat Server Started");
        System.out.println("Waiting for messages...");

        while (true) {

            byte[] data = new byte[1024];
            DatagramPacket packet =
                    new DatagramPacket(data, data.length);

            socket.receive(packet);

            // Handle each received packet in a separate thread
            new Thread(() -> handlePacket(packet)).start();
        }
    }

    static synchronized void handlePacket(DatagramPacket packet) {

        try {
            String message = new String(
                    packet.getData(), 0, packet.getLength());

            InetAddress address = packet.getAddress();
            int port = packet.getPort();

            String key = address.getHostAddress() + ":" + port;

            // Register client
            clients.put(key,
                    new InetSocketAddress(address, port));

            System.out.println(message);

            // Broadcast message to other clients
            for (Map.Entry<String, InetSocketAddress> entry
                    : clients.entrySet()) {

                if (!entry.getKey().equals(key)) {

                    byte[] data = message.getBytes();

                    DatagramPacket reply = new DatagramPacket(
                            data,
                            data.length,
                            entry.getValue().getAddress(),
                            entry.getValue().getPort());

                    socket.send(reply);
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
