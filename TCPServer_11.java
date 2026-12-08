
import java.io.*;
import java.net.*;

public class TCPServer_11 {

    public static void main(String[] args) {

        int port = 3333;

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("TCP Server Started");
            System.out.println("Server Port: " + port);
            System.out.println("Waiting for client...");

            try (Socket socket = serverSocket.accept();
                 DataInputStream in = new DataInputStream(
                         socket.getInputStream());
                 DataOutputStream out = new DataOutputStream(
                         socket.getOutputStream())) {

                System.out.println("\n----- TCP CONNECTION -----");
                System.out.println("TCP Connection Established");

                System.out.println("\n----- CONNECTION DETAILS -----");
                System.out.println("Server IP: "
                        + socket.getLocalAddress().getHostAddress());
                System.out.println("Server Port: "
                        + socket.getLocalPort());
                System.out.println("Client IP: "
                        + socket.getInetAddress().getHostAddress());
                System.out.println("Client Port: "
                        + socket.getPort());

                System.out.println("\nWaiting for calculator request...");

                String expression = in.readUTF();

                System.out.println("Request received from client: "
                        + expression);

                String result = calculate(expression);

                out.writeUTF(result);
                out.flush();

                System.out.println("Response sent to client: "
                        + result);

                System.out.println("\nTCP Connection Closed");
            }

            System.out.println("Server Stopped");

        } catch (IOException e) {
            System.out.println("Server Error: " + e.getMessage());
        }
    }

    static String calculate(String expression) {

        try {
            expression = expression.replaceAll("\\s+", "");
            String lower = expression.toLowerCase();

            // Trigonometric operations: angles in degrees
            if (lower.startsWith("sin")
                    || lower.startsWith("cos")
                    || lower.startsWith("tan")) {

                String function = lower.substring(0, 3);
                double angle = Double.parseDouble(
                        lower.substring(3));

                double radians = Math.toRadians(angle);
                double value;

                switch (function) {
                    case "sin":
                        value = Math.sin(radians);
                        break;

                    case "cos":
                        value = Math.cos(radians);
                        break;

                    default:
                        if (Math.abs(Math.cos(radians)) < 1e-12) {
                            return "Error: Tangent is undefined";
                        }
                        value = Math.tan(radians);
                }

                return function + "(" + angle + ") = " + value;
            }

            // Arithmetic operations
            java.util.regex.Matcher matcher =
                    java.util.regex.Pattern.compile(
                    "^(-?(?:\\d+(?:\\.\\d*)?|\\.\\d+))"
                    + "([+*/-])"
                    + "(-?(?:\\d+(?:\\.\\d*)?|\\.\\d+))$")
                    .matcher(expression);

            if (!matcher.matches()) {
                return "Invalid expression";
            }

            double a = Double.parseDouble(matcher.group(1));
            String operator = matcher.group(2);
            double b = Double.parseDouble(matcher.group(3));
            double value;

            switch (operator) {
                case "+":
                    value = a + b;
                    break;

                case "-":
                    value = a - b;
                    break;

                case "*":
                    value = a * b;
                    break;

                case "/":
                    if (b == 0) {
                        return "Error: Cannot divide by zero";
                    }
                    value = a / b;
                    break;

                default:
                    return "Invalid expression";
            }

            return "Result = " + value;

        } catch (Exception e) {
            return "Invalid input";
        }
    }
}
