package ma.enset.bank.transfer.coreapi;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateTransferRequest(
        @NotNull @Schema(example = "8ef0c6c8-ef83-40fd-9b40-93874f4a7d09") UUID beneficiaryId,
        @NotBlank @Schema(example = "111111111111111111111110") String sourceRib,
        @NotNull @DecimalMin(value = "100.00", inclusive = false) @Schema(example = "250.00", minimum = "100.00", exclusiveMinimum = true) BigDecimal amount,
        @NotBlank @Schema(example = "Virement mensuel") String description,
        @NotNull @Schema(example = "NORMAL") TransferType type) { }
