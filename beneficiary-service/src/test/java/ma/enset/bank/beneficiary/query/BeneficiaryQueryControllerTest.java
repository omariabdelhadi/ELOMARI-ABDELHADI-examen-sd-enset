package ma.enset.bank.beneficiary.query;

import ma.enset.bank.beneficiary.coreapi.BeneficiaryDto;
import ma.enset.bank.beneficiary.coreapi.GetAllBeneficiariesQuery;
import ma.enset.bank.beneficiary.coreapi.PersonType;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseType;
import org.axonframework.queryhandling.QueryGateway;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BeneficiaryQueryControllerTest {
    @Test
    void allBeneficiariesUsesAResponseTypeThatAcceptsAList() {
        QueryGateway queries = mock(QueryGateway.class);
        EventStore eventStore = mock(EventStore.class);
        List<BeneficiaryDto> expected = List.of(new BeneficiaryDto(
                UUID.fromString("cc1f3c42-33fb-4d50-9227-d2ef9b9a1991"),
                "Alami", "Sara", "123456789012345678901234", PersonType.PHYSICAL));

        when(queries.query(any(GetAllBeneficiariesQuery.class),
                org.mockito.ArgumentMatchers.<ResponseType<List<BeneficiaryDto>>>any()))
                .thenAnswer(invocation -> {
                    ResponseType<List<BeneficiaryDto>> responseType = invocation.getArgument(1);
                    return CompletableFuture.completedFuture(responseType.convert(new ArrayList<>(expected)));
                });

        BeneficiaryQueryController controller = new BeneficiaryQueryController(queries, eventStore);

        assertEquals(expected, controller.all());
    }
}
