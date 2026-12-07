package ma.enset.bank.chatbot;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @Size(max = 100) @Schema(description = "Identifiant de conversation ; généré s'il est absent", example = "conversation-123") String conversationId,
        @NotBlank @Size(max = 5000) @Schema(description = "Question en français", example = "Quels sont mes bénéficiaires ?") String message) { }
