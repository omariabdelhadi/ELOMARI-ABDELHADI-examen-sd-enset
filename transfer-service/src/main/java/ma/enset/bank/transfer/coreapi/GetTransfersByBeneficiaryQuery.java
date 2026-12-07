package ma.enset.bank.transfer.coreapi;

import java.util.UUID;

public record GetTransfersByBeneficiaryQuery(UUID beneficiaryId) { }
