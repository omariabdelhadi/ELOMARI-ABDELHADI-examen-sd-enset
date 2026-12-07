package ma.enset.bank.transfer.commands;

import ma.enset.bank.transfer.coreapi.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.util.UUID;

@Aggregate
public class TransferAggregate {
    private static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("100.00");
    private static final BigDecimal SUFFICIENT_BALANCE = new BigDecimal("10000.00");
    private static final BigDecimal INSUFFICIENT_BALANCE = new BigDecimal("500.00");

    @AggregateIdentifier private UUID id;
    private TransferStatus status;

    protected TransferAggregate() { }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        validateCreation(command);
        AggregateLifecycle.apply(new TransferCreatedEvent(command.id(), command.beneficiaryId(),
                command.sourceRib().trim(), command.amount(), command.description().trim(),
                command.date(), command.type()));
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        ensurePending();
        AggregateLifecycle.apply(new TransferExecutedEvent(id));
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        ensurePending();
        AggregateLifecycle.apply(new TransferRejectedEvent(id));
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        ensurePending();
        AggregateLifecycle.apply(new TransferCanceledEvent(id));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        id = event.id();
        status = TransferStatus.PENDING;
    }

    @EventSourcingHandler public void on(TransferExecutedEvent event) { status = TransferStatus.EXECUTED; }
    @EventSourcingHandler public void on(TransferRejectedEvent event) { status = TransferStatus.REJECTED; }
    @EventSourcingHandler public void on(TransferCanceledEvent event) { status = TransferStatus.CANCELED; }

    private static void validateCreation(CreateTransferCommand command) {
        if (command.beneficiaryId() == null) throw new IllegalArgumentException("L'identifiant du bénéficiaire est obligatoire.");
        if (command.sourceRib() == null || command.sourceRib().isBlank()) throw new IllegalArgumentException("Le RIB du compte source est obligatoire.");
        if (command.description() == null || command.description().isBlank()) throw new IllegalArgumentException("La description est obligatoire.");
        if (command.type() == null) throw new IllegalArgumentException("Le type de virement est obligatoire.");
        if (command.amount() == null || command.amount().compareTo(MINIMUM_AMOUNT) <= 0)
            throw new IllegalArgumentException("Le montant du virement doit être strictement supérieur à 100 DH.");
        if (command.date() == null) throw new IllegalArgumentException("La date du virement est obligatoire.");
        if (simulateAvailableBalance(command.sourceRib()).compareTo(command.amount()) < 0)
            throw new IllegalArgumentException("Solde insuffisant sur le compte source pour ce virement.");
    }

    private static BigDecimal simulateAvailableBalance(String sourceRib) {
        char lastDigit = sourceRib.charAt(sourceRib.length() - 1);
        return Character.digit(lastDigit, 10) % 2 == 0 ? SUFFICIENT_BALANCE : INSUFFICIENT_BALANCE;
    }

    private void ensurePending() {
        if (status != TransferStatus.PENDING)
            throw new IllegalStateException("Transition refusée : seul un virement PENDING peut changer d'état (état actuel : " + status + ").");
    }
}
