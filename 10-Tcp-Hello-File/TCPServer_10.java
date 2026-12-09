import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPServer_10 {
    public static void main(String[] args) {

        int port = 3333;
        Scanner sc = new Scanner(System.in);

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("TCP Server Started");
            System.out.println("Server Port: " + port);
            System.out.println("Waiting for client...");

            try (Socket socket = serverSocket.accept();
                 DataInputStream in = new DataInputStream(socket.getInputStream());
                 DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

                System.out.println("\nTCP Connection Established");

                System.out.println("\n----- CONNECTION DETAILS -----");
                System.out.println("Server IP: " + socket.getLocalAddress().getHostAddress());
                System.out.println("Server Port: " + socket.getLocalPort());
                System.out.println("Client IP: " + socket.getInetAddress().getHostAddress());
                System.out.println("Client Port: " + socket.getPort());

                // STEP 1: SAY HELLO
                System.out.println("\n----- SAY HELLO -----");

                String message = in.readUTF();
                System.out.println("Client: " + message);

                System.out.print("Enter hello message for client: ");
                String reply = sc.nextLine();

                out.writeUTF(reply);
                out.flush();

                // STEP 2: FILE TRANSFER
                System.out.println("\n----- FILE TRANSFER -----");

                out.writeUTF("READY");
                out.flush();

                String status = in.readUTF();

                if (!status.equals("OK")) {
                    out.writeUTF("File not found or invalid file.");
                    out.flush();
                } else {

                    String fileName = in.readUTF();
                    long fileSize = in.readLong();

                    System.out.println("Receiving file: " + fileName);
                    System.out.println("File size: " + fileSize + " bytes");

                    try (FileOutputStream fileOut = new FileOutputStream("receiver.txt")) {

                        byte[] buffer = new byte[4096];
                        long totalReceived = 0;

                        while (totalReceived < fileSize) {

                            int bytesRead = in.read(
                                    buffer, 0,
                                    (int) Math.min(buffer.length, fileSize - totalReceived));

                            if (bytesRead == -1) {
                                throw new IOException("File transfer interrupted.");
                            }

                            fileOut.write(buffer, 0, bytesRead);
                            totalReceived += bytesRead;
                        }
                    }

                    System.out.println("File received successfully.");
                    System.out.println("Contents copied to receiver.txt");

                    out.writeUTF("File received successfully.");
                    out.flush();
                }

                System.out.println("\nTCP Connection Closed");
            }

            System.out.println("Server Stopped");

        } catch (IOException e) {
            System.out.println("Server Error: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}
