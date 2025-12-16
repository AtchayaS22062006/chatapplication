package chat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    private ServerSocket serverSocket;
    private List<ClientHandler> clients;
    
    public ChatServer(int port) throws IOException {
        serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);
        serverSocket.bind(new InetSocketAddress(port));
        clients = new CopyOnWriteArrayList<>();
    }
    
    public void startServer() {
        System.out.println("Server started on port " + serverSocket.getLocalPort() + "...");
        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected...");
                ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    public synchronized void broadcastMessage(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    public synchronized void removeClient(ClientHandler clientHandler) {
        clients.remove(clientHandler);
    }
    
    public static void main(String[] args) {
        int port = 12345; // Example port
        if (args != null && args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port. Using default: " + port);
            }
        }
        try {
            ChatServer server = new ChatServer(port);
            server.startServer();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
