package ma.enset.bank.transfer.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CreateTransferCommand(@TargetAggregateIdentifier UUID id, UUID beneficiaryId, String sourceRib,
                                    BigDecimal amount, String description, Instant date, TransferType type) { }
