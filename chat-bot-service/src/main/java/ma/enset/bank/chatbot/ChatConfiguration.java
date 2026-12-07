package ma.enset.bank.chatbot;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfiguration {
    static final String SYSTEM_PROMPT = """
            Tu es un assistant bancaire francophone en lecture seule.
            Réponds uniquement à partir des informations obtenues en appelant les outils de consultation disponibles.
            Si les outils ne fournissent pas l'information demandée, dis clairement que tu ne la connais pas.
            N'invente jamais de RIB, d'identifiant, de statut ni de montant. Distingue les données observées des absences de données.
            Tu peux consulter les bénéficiaires et les virements, mais tu ne peux rien créer, modifier, exécuter, rejeter ni annuler.
            Ne prétends jamais avoir réalisé une opération bancaire.
            Réponds en français, clairement et sans exposer les détails techniques des outils.
            """;

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder().maxMessages(20).build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory memory) {
        return builder.defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .build();
    }
}
