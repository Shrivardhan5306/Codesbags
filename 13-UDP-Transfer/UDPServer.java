import java.io.*;
import java.net.*;

public class UDPServer {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5000);
        byte[] buffer = new byte[4096];

        System.out.println("UDP Server waiting on port 5000...");

        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        socket.receive(packet);
        String filename = new String(packet.getData(), 0, packet.getLength());
        
        FileOutputStream fileOut = new FileOutputStream("received_" + filename);
        System.out.println("Receiving file: " + filename);

        while (true) {
            packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);

            if (packet.getLength() == 0) {
                break;
            }

            fileOut.write(packet.getData(), 0, packet.getLength());
        }

        System.out.println("File completely received!");
        fileOut.close();
        socket.close();
    }
}
