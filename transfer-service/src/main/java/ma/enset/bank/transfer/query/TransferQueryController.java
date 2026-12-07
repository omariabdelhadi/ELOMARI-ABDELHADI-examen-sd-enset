package ma.enset.bank.transfer.query;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ma.enset.bank.transfer.coreapi.*;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/queries/transfers")
@Tag(name = "Consultation des virements")
public class TransferQueryController {
    private final QueryGateway queries;
    private final EventStore eventStore;
    public TransferQueryController(QueryGateway queries, EventStore eventStore) { this.queries = queries; this.eventStore = eventStore; }

    @GetMapping @Operation(summary = "Lister les virements")
    public List<TransferDto> all() {
        return queries.query(new GetAllTransfersQuery(), ResponseTypes.multipleInstancesOf(TransferDto.class)).join();
    }
    @GetMapping("/{id}") @Operation(summary = "Consulter un virement par identifiant")
    public TransferDto byId(@PathVariable("id") UUID id) {
        return notFound(queries.query(new GetTransferByIdQuery(id), TransferDto.class).join());
    }
    @GetMapping("/status/{status}") @Operation(summary = "Filtrer les virements par statut")
    public List<TransferDto> byStatus(@PathVariable("status") TransferStatus status) {
        return queries.query(new GetTransfersByStatusQuery(status), ResponseTypes.multipleInstancesOf(TransferDto.class)).join();
    }
    @GetMapping("/beneficiary/{beneficiaryId}") @Operation(summary = "Lister les virements d'un bénéficiaire")
    public List<TransferDto> byBeneficiary(@PathVariable("beneficiaryId") UUID beneficiaryId) {
        return queries.query(new GetTransfersByBeneficiaryQuery(beneficiaryId), ResponseTypes.multipleInstancesOf(TransferDto.class)).join();
    }
    @GetMapping("/{id}/events") @Operation(summary = "Afficher l'historique d'un virement")
    public List<EventView> events(@PathVariable("id") UUID id) {
        List<EventView> history = eventStore.readEvents(id.toString()).asStream()
                .map(event -> new EventView(event.getTimestamp().toString(), event.getPayloadType().getSimpleName(), event.getPayload()))
                .toList();
        if (history.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Virement introuvable.");
        return history;
    }
    private TransferDto notFound(TransferDto dto) {
        if (dto == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Virement introuvable.");
        return dto;
    }
    public record EventView(String timestamp, String type, Object payload) { }
}
