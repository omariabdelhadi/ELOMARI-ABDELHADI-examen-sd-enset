package ma.enset.bank.beneficiary.commands;

import ma.enset.bank.beneficiary.coreapi.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;
import java.util.UUID;
import java.util.regex.Pattern;

@Aggregate
public class BeneficiaryAggregate {
    private static final Pattern RIB_PATTERN = Pattern.compile("\\d{24}");
    @AggregateIdentifier private UUID id;
    private String name;
    private String firstName;
    private String rib;
    private PersonType personType;
    private boolean deleted;

    protected BeneficiaryAggregate() { }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        validate(command.name(), command.firstName(), command.rib(), command.personType());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(command.id(), command.name().trim(), trim(command.firstName()), command.rib(), command.personType()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        ensureActive();
        validate(command.name(), command.firstName(), command.rib(), command.personType());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(id, command.name().trim(), trim(command.firstName()), command.rib(), command.personType()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        ensureActive();
        AggregateLifecycle.apply(new BeneficiaryDeletedEvent(id));
    }

    @EventSourcingHandler public void on(BeneficiaryCreatedEvent event) {
        id = event.id(); name = event.name(); firstName = event.firstName(); rib = event.rib(); personType = event.personType();
    }
    @EventSourcingHandler public void on(BeneficiaryUpdatedEvent event) {
        name = event.name(); firstName = event.firstName(); rib = event.rib(); personType = event.personType();
    }
    @EventSourcingHandler public void on(BeneficiaryDeletedEvent event) { deleted = true; }

    private static void validate(String name, String firstName, String rib, PersonType type) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire.");
        if (type == null) throw new IllegalArgumentException("Le type de personne est obligatoire.");
        if (type == PersonType.PHYSICAL && (firstName == null || firstName.isBlank())) throw new IllegalArgumentException("Le prénom est obligatoire pour une personne physique.");
        if (!isValidRib(rib)) throw new IllegalArgumentException("RIB invalide : 24 chiffres requis et la valeur doit être divisible par 97.");
    }

    private static boolean isValidRib(String rib) {
        return rib != null && RIB_PATTERN.matcher(rib).matches() && new BigInteger(rib).mod(BigInteger.valueOf(97)).signum() == 0;
    }
    private void ensureActive() { if (deleted) throw new IllegalStateException("Ce bénéficiaire a été supprimé et ne peut plus être modifié."); }
    private static String trim(String value) { return value == null ? null : value.trim(); }
}
