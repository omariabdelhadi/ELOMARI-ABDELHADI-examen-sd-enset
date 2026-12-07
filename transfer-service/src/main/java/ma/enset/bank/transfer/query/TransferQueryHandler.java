package ma.enset.bank.transfer.query;

import ma.enset.bank.transfer.coreapi.*;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class TransferQueryHandler {
    private final TransferRepository repository;
    public TransferQueryHandler(TransferRepository repository) { this.repository = repository; }

    @QueryHandler public List<TransferDto> handle(GetAllTransfersQuery query) {
        return repository.findAll().stream().map(this::dto).collect(Collectors.toCollection(ArrayList::new));
    }
    @QueryHandler public TransferDto handle(GetTransferByIdQuery query) {
        return repository.findById(query.id()).map(this::dto).orElse(null);
    }
    @QueryHandler public List<TransferDto> handle(GetTransfersByStatusQuery query) {
        return repository.findByStatus(query.status().name()).stream().map(this::dto).collect(Collectors.toCollection(ArrayList::new));
    }
    @QueryHandler public List<TransferDto> handle(GetTransfersByBeneficiaryQuery query) {
        return repository.findByBeneficiaryId(query.beneficiaryId()).stream().map(this::dto).collect(Collectors.toCollection(ArrayList::new));
    }
    private TransferDto dto(Transfer transfer) {
        return new TransferDto(transfer.getId(), transfer.getBeneficiaryId(), transfer.getSourceRib(),
                transfer.getAmount(), transfer.getDescription(), transfer.getDate(), transfer.getType(), transfer.getStatus());
    }
}
