package ma.enset.bank.chatbot;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import io.modelcontextprotocol.client.McpSyncClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ChatService {
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private final ChatClient chatClient;
    private final List<McpSyncClient> mcpClients;

    public ChatService(ChatClient chatClient, List<McpSyncClient> mcpClients) {
        this.chatClient = chatClient;
        this.mcpClients = mcpClients;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void checkMcpAvailabilityInBackground() {
        for (int index = 0; index < mcpClients.size(); index++) {
            final int serverIndex = index;
            java.util.concurrent.CompletableFuture.runAsync(() -> {
                try {
                    initializeClient(mcpClients.get(serverIndex));
                    log.info("Serveur MCP {} initialisé et disponible.", serverName(serverIndex));
                } catch (RuntimeException exception) {
                    log.warn("Serveur MCP {} indisponible au démarrage; le chatbot reste actif et réessaiera lors d'un POST /chat.", serverName(serverIndex));
                    log.debug("Détail de l'indisponibilité de {}", serverName(serverIndex), exception);
                }
            });
        }
    }

    public ChatResponse chat(ChatRequest request) {
        String conversationId = request.conversationId() == null || request.conversationId().isBlank()
                ? UUID.randomUUID().toString() : request.conversationId().trim();
        String answer = chatClient.prompt()
                .user(request.message())
                .toolCallbacks(availableToolCallbacks())
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
        return new ChatResponse(conversationId, answer == null ? "Je ne dispose pas d'une réponse exploitable." : answer);
    }

    private ToolCallback[] availableToolCallbacks() {
        List<ToolCallback> callbacks = new ArrayList<>();
        for (int index = 0; index < mcpClients.size(); index++) {
            McpSyncClient client = mcpClients.get(index);
            try {
                initializeClient(client);
                callbacks.addAll(List.of(new SyncMcpToolCallbackProvider(client).getToolCallbacks()));
            } catch (RuntimeException exception) {
                log.warn("Serveur MCP {} indisponible; le chatbot continue avec les autres serveurs.", serverName(index));
                log.debug("Détail de l'indisponibilité de {}", serverName(index), exception);
            }
        }
        if (callbacks.isEmpty()) {
            throw new McpServicesUnavailableException("Aucun serveur métier MCP n'est disponible pour cette demande.");
        }
        return callbacks.toArray(ToolCallback[]::new);
    }

    private void initializeClient(McpSyncClient client) {
        synchronized (client) {
            if (!client.isInitialized()) {
                client.initialize();
            }
        }
    }

    private String serverName(int index) {
        return switch (index) {
            case 0 -> "beneficiary-service";
            case 1 -> "transfer-service";
            default -> "serveur MCP " + (index + 1);
        };
    }
}
