package chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    private Socket socket;
    private PrintWriter output;
    private BufferedReader input;

    public ChatClient(String ip, int port) throws IOException {
        socket = new Socket(ip, port);
        output = new PrintWriter(socket.getOutputStream(), true);
        input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter your username:");
        String username = scanner.nextLine();
        new Thread(new ReceiveMessagesTask()).start();
        System.out.println("Connected to the chat server.");
        while (true) {
            String message = scanner.nextLine();
            if (message.equalsIgnoreCase("exit")) {
                output.println("exit");
                break;
            }
            output.println(username + ": " + message);
        }
        close();
    }

    private void close() {
        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private class ReceiveMessagesTask implements Runnable {
        @Override
        public void run() {
            try {
                String message;
                while ((message = input.readLine()) != null) {
                    System.out.println(message);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String ip = null;
        Integer port = null;
        if (args != null && args.length >= 2) {
            ip = args[0];
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                port = null;
            }
        }

        if (ip == null || port == null) {
            System.out.println("Usage: java -cp bin chat.ChatClient <server-ip> <port>");
            System.out.println("Enter server IP:");
            ip = scanner.nextLine().trim();
            System.out.println("Enter server port:");
            port = Integer.parseInt(scanner.nextLine().trim());
        }
        try {
            ChatClient client = new ChatClient(ip, port);
            client.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
