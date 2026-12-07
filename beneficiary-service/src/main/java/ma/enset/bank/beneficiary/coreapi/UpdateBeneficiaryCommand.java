package ma.enset.bank.beneficiary.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.util.UUID;

public record UpdateBeneficiaryCommand(@TargetAggregateIdentifier UUID id, String name, String firstName, String rib, PersonType personType) { }
