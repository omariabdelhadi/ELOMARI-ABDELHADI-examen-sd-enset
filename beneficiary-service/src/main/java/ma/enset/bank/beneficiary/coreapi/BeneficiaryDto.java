package ma.enset.bank.beneficiary.coreapi;

import java.util.UUID;

public record BeneficiaryDto(UUID id, String name, String firstName, String rib, PersonType personType) { }
