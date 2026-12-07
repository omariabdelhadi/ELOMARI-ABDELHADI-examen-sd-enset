package ma.enset.bank.beneficiary.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.util.UUID;

public record DeleteBeneficiaryCommand(@TargetAggregateIdentifier UUID id) { }
