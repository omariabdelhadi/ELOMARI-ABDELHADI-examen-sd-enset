package ma.enset.bank.transfer.commands;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.enset.bank.transfer.coreapi.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/transfers")
@Tag(name = "Commandes virements", description = "Création et transitions de statut")
public class TransferCommandController {
    private final CommandGateway commands;
    public TransferCommandController(CommandGateway commands) { this.commands = commands; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un virement", description = "Exemple : {\"beneficiaryId\":\"8ef0c6c8-ef83-40fd-9b40-93874f4a7d09\",\"sourceRib\":\"111111111111111111111110\",\"amount\":250.00,\"description\":\"Virement mensuel\",\"type\":\"NORMAL\"}")
    public CompletableFuture<TransferDto> create(@Valid @RequestBody CreateTransferRequest request) {
        UUID id = UUID.randomUUID();
        Instant date = Instant.now();
        return commands.send(new CreateTransferCommand(id, request.beneficiaryId(), request.sourceRib(),
                        request.amount(), request.description(), date, request.type()))
                .thenApply(ignored -> new TransferDto(id, request.beneficiaryId(), request.sourceRib().trim(),
                        request.amount(), request.description().trim(), date, request.type(), TransferStatus.PENDING));
    }

    @PutMapping("/{id}/execute")
    @Operation(summary = "Exécuter un virement PENDING")
    public CompletableFuture<Void> execute(@PathVariable("id") UUID id) { return commands.send(new ExecuteTransferCommand(id)); }

    @PutMapping("/{id}/reject")
    @Operation(summary = "Rejeter un virement PENDING")
    public CompletableFuture<Void> reject(@PathVariable("id") UUID id) { return commands.send(new RejectTransferCommand(id)); }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Annuler un virement PENDING")
    public CompletableFuture<Void> cancel(@PathVariable("id") UUID id) { return commands.send(new CancelTransferCommand(id)); }
}
