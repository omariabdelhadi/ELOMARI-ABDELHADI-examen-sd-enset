package ma.enset.bank.chatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChatBotServiceApplication {
    public static void main(String[] args) {
        if (System.getenv("OPENAI_API_KEY") == null || System.getenv("OPENAI_API_KEY").isBlank()) {
            throw new IllegalStateException("Configuration requise : la variable d'environnement OPENAI_API_KEY doit être définie.");
        }
        SpringApplication.run(ChatBotServiceApplication.class, args);
    }
}
