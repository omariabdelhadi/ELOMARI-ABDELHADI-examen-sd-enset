package ma.enset.bank.beneficiary.query;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, UUID> {
    Optional<Beneficiary> findByRib(String rib);
}
