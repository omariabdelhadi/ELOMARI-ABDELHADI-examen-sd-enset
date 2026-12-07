package ma.enset.bank.beneficiary.commands;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.enset.bank.beneficiary.coreapi.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/beneficiaries")
@Tag(name = "Commandes bénéficiaires", description = "Création, modification et suppression")
public class BeneficiaryCommandController {
    private final CommandGateway commands;
    private final QueryGateway queries;
    public BeneficiaryCommandController(CommandGateway commands, QueryGateway queries) { this.commands = commands; this.queries = queries; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un bénéficiaire", description = "Exemple : {\"name\":\"Alami\",\"firstName\":\"Sara\",\"rib\":\"123456789012345678901234\",\"personType\":\"PHYSICAL\"}")
    public CompletableFuture<BeneficiaryDto> create(@Valid @RequestBody BeneficiaryRequest request) {
        UUID id = UUID.randomUUID();
        ensureRibAvailable(request.rib(), null);
        return commands.send(new CreateBeneficiaryCommand(id, request.name(), request.firstName(), request.rib(), request.personType()))
                .thenApply(ignored -> new BeneficiaryDto(id, request.name().trim(), trim(request.firstName()), request.rib(), request.personType()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un bénéficiaire", description = "Le corps contient name, firstName, rib et personType.")
    public CompletableFuture<Void> update(@PathVariable("id") UUID id, @Valid @RequestBody BeneficiaryRequest request) {
        BeneficiaryDto existing = findById(id);
        if (existing == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bénéficiaire introuvable.");
        if (!existing.rib().equals(request.rib())) ensureRibAvailable(request.rib(), id);
        return commands.send(new UpdateBeneficiaryCommand(id, request.name(), request.firstName(), request.rib(), request.personType()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un bénéficiaire")
    public CompletableFuture<Void> delete(@PathVariable("id") UUID id) {
        if (findById(id) == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bénéficiaire introuvable.");
        return commands.send(new DeleteBeneficiaryCommand(id));
    }

    private void ensureRibAvailable(String rib, UUID exceptId) {
        BeneficiaryDto found = queries.query(new GetBeneficiaryByRibQuery(rib), BeneficiaryDto.class).join();
        if (found != null && !found.id().equals(exceptId)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce RIB est déjà associé à un bénéficiaire.");
    }
    private BeneficiaryDto findById(UUID id) { return queries.query(new GetBeneficiaryByIdQuery(id), BeneficiaryDto.class).join(); }
    private static String trim(String s) { return s == null ? null : s.trim(); }
}
