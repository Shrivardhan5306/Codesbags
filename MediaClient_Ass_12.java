import java.io.*;
import java.net.*;
import java.util.Locale;
import java.util.Scanner;

public class MediaClient_Ass_12 {

    static boolean isAudio(String name) {
        String f = name.toLowerCase(Locale.ROOT);
        return f.endsWith(".mp3")
                || f.endsWith(".wav")
                || f.endsWith(".aac");
    }

    static boolean isVideo(String name) {
        String f = name.toLowerCase(Locale.ROOT);
        return f.endsWith(".mp4")
                || f.endsWith(".mkv")
                || f.endsWith(".avi");
    }

    public static void main(String[] args) {

        int port = 5000;

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.println("================================");
            System.out.println("       TCP MEDIA CLIENT");
            System.out.println("================================");
            System.out.println("1. Audio File Transfer");
            System.out.println("2. Video File Transfer");
            System.out.print("Enter your choice (1 or 2): ");

            int choice = Integer.parseInt(scanner.nextLine().trim());

            if (choice != 1 && choice != 2) {
                System.out.println("Invalid selection!");
                return;
            }

            System.out.print("Enter file name or path: ");
            File file = new File(scanner.nextLine().trim());

            if (!file.isFile() || !file.exists()) {
                System.out.println("Error: File not found!");
                return;
            }

            String name = file.getName();

            if (choice == 1 && !isAudio(name)) {
                System.out.println(
                    "Invalid audio format! Use .mp3, .wav or .aac");
                return;
            }

            if (choice == 2 && !isVideo(name)) {
                System.out.println(
                    "Invalid video format! Use .mp4, .mkv or .avi");
                return;
            }

            try (Socket socket = new Socket("localhost", port);
                 DataOutputStream out = new DataOutputStream(
                         socket.getOutputStream());
                 DataInputStream in = new DataInputStream(
                         socket.getInputStream());
                 FileInputStream fileIn = new FileInputStream(file)) {

                System.out.println("Connected to Server!");

                // Send file metadata
                out.writeUTF(name);
                out.writeLong(file.length());

                // Send binary file contents
                byte[] buffer = new byte[8192];
                int bytesRead;

                while ((bytesRead = fileIn.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }

                out.flush();

                System.out.println("File sent successfully: " + name);
                System.out.println("Server: " + in.readUTF());
            }

        } catch (IOException | NumberFormatException e) {
            System.out.println("Client Error: " + e.getMessage());
        }

        System.out.println("Connection closed.");
    }
}
