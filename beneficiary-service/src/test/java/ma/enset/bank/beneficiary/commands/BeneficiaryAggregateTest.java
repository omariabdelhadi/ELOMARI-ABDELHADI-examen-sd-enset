package ma.enset.bank.beneficiary.commands;

import ma.enset.bank.beneficiary.coreapi.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.UUID;

class BeneficiaryAggregateTest {
    private AggregateTestFixture<BeneficiaryAggregate> fixture;
    private final UUID id = UUID.fromString("cc1f3c42-33fb-4d50-9227-d2ef9b9a1991");
    private static final String VALID_RIB = "123456789012345678901234";
    @BeforeEach void setUp() { fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class); }

    @Test void createValidBeneficiary() {
        fixture.givenNoPriorActivity().when(new CreateBeneficiaryCommand(id,"Alami","Sara",VALID_RIB,PersonType.PHYSICAL))
                .expectSuccessfulHandlerExecution().expectEvents(new BeneficiaryCreatedEvent(id,"Alami","Sara",VALID_RIB,PersonType.PHYSICAL));
    }
    @Test void rejectInvalidRib() {
        fixture.givenNoPriorActivity().when(new CreateBeneficiaryCommand(id,"Alami","Sara","123456789012345678901235",PersonType.PHYSICAL))
                .expectException(IllegalArgumentException.class);
    }
    @Test void rejectRibWithWrongLength() {
        fixture.givenNoPriorActivity().when(new CreateBeneficiaryCommand(id,"Alami","Sara","12345678901234567890126",PersonType.PHYSICAL))
                .expectException(IllegalArgumentException.class);
    }
    @Test void requireFirstNameForPhysicalPerson() {
        fixture.givenNoPriorActivity().when(new CreateBeneficiaryCommand(id,"Alami"," ",VALID_RIB,PersonType.PHYSICAL))
                .expectException(IllegalArgumentException.class);
    }
    @Test void updateBeneficiary() {
        fixture.given(new BeneficiaryCreatedEvent(id,"Alami","Sara",VALID_RIB,PersonType.PHYSICAL))
                .when(new UpdateBeneficiaryCommand(id,"El Amrani","Lina",VALID_RIB,PersonType.PHYSICAL))
                .expectSuccessfulHandlerExecution().expectEvents(new BeneficiaryUpdatedEvent(id,"El Amrani","Lina",VALID_RIB,PersonType.PHYSICAL));
    }
    @Test void cannotUpdateAfterDeletion() {
        fixture.given(new BeneficiaryCreatedEvent(id,"Alami","Sara",VALID_RIB,PersonType.PHYSICAL), new BeneficiaryDeletedEvent(id))
                .when(new UpdateBeneficiaryCommand(id,"El Amrani","Lina",VALID_RIB,PersonType.PHYSICAL))
                .expectException(IllegalStateException.class);
    }
}
