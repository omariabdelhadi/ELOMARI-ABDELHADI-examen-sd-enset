package ma.enset.bank.transfer.query;

import ma.enset.bank.transfer.coreapi.*;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Component
public class TransferProjection {
    private final TransferRepository repository;
    public TransferProjection(TransferRepository repository) { this.repository = repository; }

    @EventHandler @Transactional
    public void on(TransferCreatedEvent event) {
        repository.save(new Transfer(event.id(), event.beneficiaryId(), event.sourceRib(), event.amount(),
                event.description(), event.date(), event.type(), TransferStatus.PENDING));
    }
    @EventHandler @Transactional public void on(TransferExecutedEvent event) { updateStatus(event.id(), TransferStatus.EXECUTED); }
    @EventHandler @Transactional public void on(TransferRejectedEvent event) { updateStatus(event.id(), TransferStatus.REJECTED); }
    @EventHandler @Transactional public void on(TransferCanceledEvent event) { updateStatus(event.id(), TransferStatus.CANCELED); }

    private void updateStatus(UUID id, TransferStatus status) {
        repository.findById(id).ifPresent(transfer -> { transfer.changeStatus(status); repository.save(transfer); });
    }
}
