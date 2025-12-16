package chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private ChatServer server;
    private PrintWriter output;

    public ClientHandler(Socket clientSocket, ChatServer server) throws IOException {
        this.clientSocket = clientSocket;
        this.server = server;
        this.output = new PrintWriter(clientSocket.getOutputStream(), true);
    }

    @Override
    public void run() {
        BufferedReader input = null;
        try {
            input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            String message;
            while ((message = input.readLine()) != null) {
                if (message.trim().equalsIgnoreCase("exit")) {
                    break;
                }
                System.out.println("Received: " + message);
                server.broadcastMessage(message);
            }
        } catch (IOException e) {
            if (!clientSocket.isClosed()) {
                e.printStackTrace();
            }
        } finally {
            server.removeClient(this);
            try {
                if (input != null) {
                    input.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendMessage(String message) {
        output.println(message);
    }
}
