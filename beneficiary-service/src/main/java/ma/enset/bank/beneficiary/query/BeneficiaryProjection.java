package ma.enset.bank.beneficiary.query;

import ma.enset.bank.beneficiary.coreapi.*;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BeneficiaryProjection {
    private final BeneficiaryRepository repository;
    public BeneficiaryProjection(BeneficiaryRepository repository) { this.repository = repository; }
    @EventHandler @Transactional public void on(BeneficiaryCreatedEvent e) { repository.save(new Beneficiary(e.id(),e.name(),e.firstName(),e.rib(),e.personType())); }
    @EventHandler @Transactional public void on(BeneficiaryUpdatedEvent e) { repository.findById(e.id()).ifPresent(b -> { b.update(e.name(),e.firstName(),e.rib(),e.personType()); repository.save(b); }); }
    @EventHandler @Transactional public void on(BeneficiaryDeletedEvent e) { repository.deleteById(e.id()); }
}
