package ma.enset.bank.beneficiary;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.axonframework.serialization.RevisionResolver;
import org.axonframework.serialization.Serializer;
import org.axonframework.serialization.json.JacksonSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AxonMessageSerializerConfiguration {
    @Bean("messageSerializer")
    public Serializer messageSerializer(RevisionResolver revisionResolver, ObjectMapper objectMapper) {
        return JacksonSerializer.builder()
                .revisionResolver(revisionResolver)
                .objectMapper(objectMapper.copy())
                .defaultTyping()
                .build();
    }
}
