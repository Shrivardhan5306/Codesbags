
import java.io.*;
import java.net.*;
import java.util.Locale;

public class MediaServer_Ass_12 {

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

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("TCP Media Server Started");
            System.out.println("Server Port: " + port);
            System.out.println("Waiting for client...");

            try (Socket socket = serverSocket.accept();
                 DataInputStream in = new DataInputStream(
                         socket.getInputStream());
                 DataOutputStream out = new DataOutputStream(
                         socket.getOutputStream())) {

                System.out.println("Client connected!");
                System.out.println("Client IP: "
                        + socket.getInetAddress().getHostAddress());

                // Receive metadata
                String fileName = in.readUTF();
                long fileSize = in.readLong();

                System.out.println("Incoming file: " + fileName);
                System.out.println("File size: " + fileSize + " bytes");

                // Validate media format
                if (!isAudio(fileName) && !isVideo(fileName)) {
                    out.writeUTF("Error: Unsupported media format.");
                    out.flush();
                    return;
                }

                String targetName = "received_" + fileName;
                File destination = new File(targetName);

                System.out.println("Valid media format accepted.");

                // Receive exactly the advertised number of bytes
                try (FileOutputStream fileOut =
                             new FileOutputStream(destination)) {

                    byte[] buffer = new byte[8192];
                    long totalReceived = 0;

                    while (totalReceived < fileSize) {

                        int bytesRead = in.read(
                                buffer, 0,
                                (int) Math.min(
                                        buffer.length,
                                        fileSize - totalReceived));

                        if (bytesRead == -1) {
                            throw new IOException(
                                    "File transfer interrupted.");
                        }

                        fileOut.write(buffer, 0, bytesRead);
                        totalReceived += bytesRead;
                    }
                }

                System.out.println("File received successfully.");
                System.out.println("Saved as: " + targetName);

                out.writeUTF(
                        "File received successfully: " + targetName);
                out.flush();

                System.out.println("TCP Connection Closed");
            }

        } catch (IOException e) {
            System.out.println("Server Error: " + e.getMessage());
        }

        System.out.println("Server Stopped");
    }
}
