package ma.enset.bank.beneficiary.query;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ma.enset.bank.beneficiary.coreapi.*;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/queries/beneficiaries")
@Tag(name = "Consultation des bénéficiaires")
public class BeneficiaryQueryController {
    private final QueryGateway queries;
    private final EventStore eventStore;
    public BeneficiaryQueryController(QueryGateway queries, EventStore eventStore) { this.queries = queries; this.eventStore = eventStore; }

    @GetMapping @Operation(summary = "Lister les bénéficiaires")
    public List<BeneficiaryDto> all() { return queries.query(new GetAllBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(BeneficiaryDto.class)).join(); }
    @GetMapping("/{id}") @Operation(summary = "Consulter un bénéficiaire par identifiant")
    public BeneficiaryDto byId(@PathVariable("id") UUID id) { return notFound(queries.query(new GetBeneficiaryByIdQuery(id), BeneficiaryDto.class).join()); }
    @GetMapping("/rib/{rib}") @Operation(summary = "Consulter un bénéficiaire par RIB")
    public BeneficiaryDto byRib(@PathVariable("rib") String rib) { return notFound(queries.query(new GetBeneficiaryByRibQuery(rib), BeneficiaryDto.class).join()); }
    @GetMapping("/{id}/events") @Operation(summary = "Afficher l'historique des événements")
    public List<EventView> events(@PathVariable("id") UUID id) {
        List<EventView> history = eventStore.readEvents(id.toString()).asStream()
                .map(event -> new EventView(event.getTimestamp().toString(), event.getPayloadType().getSimpleName(), event.getPayload()))
                .toList();
        if (history.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bénéficiaire introuvable.");
        return history;
    }
    private BeneficiaryDto notFound(BeneficiaryDto dto) {
        if (dto == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bénéficiaire introuvable.");
        return dto;
    }
    public record EventView(String timestamp, String type, Object payload) { }
}
