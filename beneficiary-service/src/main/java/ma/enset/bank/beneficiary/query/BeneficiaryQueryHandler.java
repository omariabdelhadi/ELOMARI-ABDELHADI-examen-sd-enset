package ma.enset.bank.beneficiary.query;

import ma.enset.bank.beneficiary.coreapi.*;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class BeneficiaryQueryHandler {
    private final BeneficiaryRepository repository;
    public BeneficiaryQueryHandler(BeneficiaryRepository repository) { this.repository = repository; }
    @QueryHandler public List<BeneficiaryDto> handle(GetAllBeneficiariesQuery query) {
        return new ArrayList<>(repository.findAll().stream().map(this::dto).toList());
    }
    @QueryHandler public BeneficiaryDto handle(GetBeneficiaryByIdQuery query) { return repository.findById(query.id()).map(this::dto).orElse(null); }
    @QueryHandler public BeneficiaryDto handle(GetBeneficiaryByRibQuery query) { return repository.findByRib(query.rib()).map(this::dto).orElse(null); }
    private BeneficiaryDto dto(Beneficiary b) { return new BeneficiaryDto(b.getId(),b.getName(),b.getFirstName(),b.getRib(),b.getPersonType()); }
}
