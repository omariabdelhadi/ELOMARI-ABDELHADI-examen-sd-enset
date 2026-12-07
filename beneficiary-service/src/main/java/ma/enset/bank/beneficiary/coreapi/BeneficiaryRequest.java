package ma.enset.bank.beneficiary.coreapi;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BeneficiaryRequest(
        @NotBlank @Schema(example = "Alami") String name,
        @Schema(example = "Sara") String firstName,
        @NotBlank @Schema(example = "123456789012345678901234") String rib,
        @NotNull @Schema(example = "PHYSICAL") PersonType personType) { }
