package ma.enset.bank.chatbot;

public class McpServicesUnavailableException extends RuntimeException {
    public McpServicesUnavailableException(String message) {
        super(message);
    }
}
