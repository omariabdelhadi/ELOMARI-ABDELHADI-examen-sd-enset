package ma.enset.bank.beneficiary.query;

import ma.enset.bank.beneficiary.BeneficiaryServiceApplication;
import ma.enset.bank.beneficiary.coreapi.BeneficiaryDto;
import ma.enset.bank.beneficiary.coreapi.GetAllBeneficiariesQuery;
import ma.enset.bank.beneficiary.coreapi.PersonType;
import org.axonframework.config.Configuration;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.serialization.SerializedObject;
import org.axonframework.serialization.Serializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        classes = BeneficiaryServiceApplication.class,
        properties = {
                "axon.axonserver.enabled=false",
                "spring.datasource.url=jdbc:h2:mem:beneficiary_query_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
        }
)
class BeneficiaryQueryGatewayIntegrationTest {
    @Autowired private QueryGateway queryGateway;
    @Autowired private BeneficiaryRepository repository;
    @Autowired private Configuration axonConfiguration;

    @BeforeEach
    void prepareReadModel() {
        repository.deleteAll();
        repository.save(new Beneficiary(
                UUID.fromString("8ef0c6c8-ef83-40fd-9b40-93874f4a7d09"),
                "Alami", "Sara", "123456789012345678901234", PersonType.PHYSICAL));
    }

    @Test
    void getAllQueryReturnsTypedDtosThroughSpringQueryGateway() throws Exception {
        List<BeneficiaryDto> result = queryGateway.query(
                        new GetAllBeneficiariesQuery(),
                        ResponseTypes.multipleInstancesOf(BeneficiaryDto.class))
                .get(5, TimeUnit.SECONDS);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertInstanceOf(BeneficiaryDto.class, result.get(0));
        assertEquals("Alami", result.get(0).name());
    }

    @Test
    void messageSerializerPreservesDtoTypesInsideLists() {
        List<BeneficiaryDto> original = new ArrayList<>(List.of(new BeneficiaryDto(
                UUID.fromString("8ef0c6c8-ef83-40fd-9b40-93874f4a7d09"),
                "Alami", "Sara", "123456789012345678901234", PersonType.PHYSICAL)));
        Serializer serializer = axonConfiguration.messageSerializer();
        SerializedObject<byte[]> serialized = serializer.serialize(original, byte[].class);

        Object restored = serializer.deserialize(serialized);

        assertTrue(restored instanceof List<?>);
        assertInstanceOf(BeneficiaryDto.class, ((List<?>) restored).get(0));
    }
}
