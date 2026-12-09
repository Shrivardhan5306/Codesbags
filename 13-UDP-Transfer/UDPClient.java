import java.io.*;
import java.net.*;
import java.util.Scanner;

public class UDPClient {
    public static void main(String[] args) throws Exception {
      
        DatagramSocket socket = new DatagramSocket();
        InetAddress ip = InetAddress.getByName("localhost");
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter filename to send (e.g., script.py, song.mp3): ");
        String filename = scanner.nextLine();

        byte[] nameBytes = filename.getBytes();
        socket.send(new DatagramPacket(nameBytes, nameBytes.length, ip, 5000));

        FileInputStream fileIn = new FileInputStream(filename);
        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = fileIn.read(buffer)) != -1) {
            socket.send(new DatagramPacket(buffer, bytesRead, ip, 5000));
            Thread.sleep(1); 
        }

        socket.send(new DatagramPacket(new byte[0], 0, ip, 5000));

        System.out.println("File sent successfully!");
        fileIn.close();
        socket.close();
        scanner.close();
    }
}