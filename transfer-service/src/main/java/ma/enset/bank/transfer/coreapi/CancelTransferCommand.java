package ma.enset.bank.transfer.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.util.UUID;

public record CancelTransferCommand(@TargetAggregateIdentifier UUID id) { }
