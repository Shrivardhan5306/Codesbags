import java.net.*;
import java.util.Scanner;

public class UDPClient {

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket();

        InetAddress server =
                InetAddress.getByName("127.0.0.1");

        int port = 5000;

        // Receiving thread
        Thread receiver = new Thread(() -> {

            try {
                while (true) {

                    byte[] data = new byte[1024];

                    DatagramPacket packet =
                            new DatagramPacket(data, data.length);

                    socket.receive(packet);

                    String message = new String(
                            packet.getData(), 0, packet.getLength());

                    System.out.println("\n" + message);
                }

            } catch (Exception e) {
                System.out.println("Receiver stopped.");
            }
        });

        receiver.setDaemon(true);
        receiver.start();

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        // Send initial join packet so the server registers this client immediately
        String joinMsg = name + " joined the chat.";
        byte[] joinData = joinMsg.getBytes();
        socket.send(new DatagramPacket(joinData, joinData.length, server, port));

        System.out.println("UDP Chat Started. Type exit to quit.");

        while (true) {
            String message = sc.nextLine();

            if (message.equalsIgnoreCase("exit"))
                break;

            String text = name + ": " + message;
            byte[] data = text.getBytes();

            DatagramPacket packet = new DatagramPacket(
                    data,
                    data.length,
                    server,
                    port);

            socket.send(packet);
            System.out.println("You: " + message);
        }

        socket.close();
        sc.close();
    }
}

