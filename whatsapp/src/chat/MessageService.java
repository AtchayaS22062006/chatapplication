package chat;

public interface MessageService {
    void sendMessage(Message message);
    void broadcastMessage(Message message);
}
