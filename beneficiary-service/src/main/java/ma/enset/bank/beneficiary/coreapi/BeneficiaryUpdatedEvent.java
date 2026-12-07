package ma.enset.bank.beneficiary.coreapi;

import java.util.UUID;

public record BeneficiaryUpdatedEvent(UUID id, String name, String firstName, String rib, PersonType personType) { }
