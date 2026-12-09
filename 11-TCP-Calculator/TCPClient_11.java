
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPClient_11 {

    public static void main(String[] args) {

        int port = 3333;

        try (Scanner sc = new Scanner(System.in);
             Socket socket = new Socket("localhost", port);
             DataInputStream in = new DataInputStream(
                     socket.getInputStream());
             DataOutputStream out = new DataOutputStream(
                     socket.getOutputStream())) {

            System.out.println("================================");
            System.out.println("          TCP CLIENT");
            System.out.println("================================");
            System.out.println("Connected to Server!");

            System.out.println("\n----- CALCULATOR -----");
            System.out.println("Arithmetic examples: 99/11, 3+4, 10-5, 6*7");
            System.out.println("Trigonometry examples: sin30, cos60, tan45");

            System.out.print("\nEnter expression: ");
            String expression = sc.nextLine();

            out.writeUTF(expression);
            out.flush();

            String result = in.readUTF();

            System.out.println("\nServer: " + result);

        } catch (IOException e) {
            System.out.println("Client Error: " + e.getMessage());
        }

        System.out.println("Connection closed.");
    }
}
