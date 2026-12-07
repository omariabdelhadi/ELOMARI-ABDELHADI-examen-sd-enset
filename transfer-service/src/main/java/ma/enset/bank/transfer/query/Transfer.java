package ma.enset.bank.transfer.query;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ma.enset.bank.transfer.coreapi.TransferStatus;
import ma.enset.bank.transfer.coreapi.TransferType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transfers")
public class Transfer {
    @Id private UUID id;
    private UUID beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private Instant date;
    private String type;
    private String status;

    protected Transfer() { }
    public Transfer(UUID id, UUID beneficiaryId, String sourceRib, BigDecimal amount,
                    String description, Instant date, TransferType type, TransferStatus status) {
        this.id = id; this.beneficiaryId = beneficiaryId; this.sourceRib = sourceRib;
        this.amount = amount; this.description = description; this.date = date;
        this.type = type.name(); this.status = status.name();
    }
    public UUID getId() { return id; }
    public UUID getBeneficiaryId() { return beneficiaryId; }
    public String getSourceRib() { return sourceRib; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public Instant getDate() { return date; }
    public TransferType getType() { return TransferType.valueOf(type); }
    public TransferStatus getStatus() { return TransferStatus.valueOf(status); }
    public void changeStatus(TransferStatus status) { this.status = status.name(); }
}
