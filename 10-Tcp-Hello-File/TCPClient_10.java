import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPClient_10 {

    public static void main(String[] args) {

        int port = 3333;
        Scanner sc = new Scanner(System.in);

        try (Socket socket = new Socket("localhost", port);
             DataInputStream in = new DataInputStream(
                     socket.getInputStream());
             DataOutputStream out = new DataOutputStream(
                     socket.getOutputStream())) {

            System.out.println("TCP Client Started");
            System.out.println("Connected to Server!");

            // STEP 1: SAY HELLO
            System.out.println("\n----- SAY HELLO -----");

            System.out.print("Enter message: ");
            String message = sc.nextLine();

            out.writeUTF(message);
            out.flush();

            String response = in.readUTF();
            System.out.println("Server: " + response);

            // STEP 2: FILE TRANSFER
            System.out.println("\n----- FILE TRANSFER -----");

            String ready = in.readUTF();

            if (!ready.equals("READY")) {
                System.out.println("Server is not ready.");
                return;
            }

            System.out.print("Enter text file name or path: ");
            File file = new File(sc.nextLine());

            if (!file.exists() || !file.isFile()) {
                out.writeUTF("ERROR");
                out.flush();

                System.out.println("Server: " + in.readUTF());
                return;
            }

            out.writeUTF("OK");
            out.writeUTF(file.getName());
            out.writeLong(file.length());

            try (FileInputStream fileIn =
                         new FileInputStream(file)) {

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = fileIn.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }

                out.flush();
            }

            System.out.println("File sent successfully!");

            String fileResponse = in.readUTF();
            System.out.println("Server: " + fileResponse);

        } catch (IOException e) {
            System.out.println("Client Error: " + e.getMessage());
        } finally {
            sc.close();
        }

        System.out.println("Connection closed.");
    }
}
