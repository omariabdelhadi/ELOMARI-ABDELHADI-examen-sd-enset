package ma.enset.bank.beneficiary.query.mcp;

import ma.enset.bank.beneficiary.coreapi.*;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class BeneficiaryMcpTools {
    private static final Logger log = LoggerFactory.getLogger(BeneficiaryMcpTools.class);
    private final QueryGateway queries;

    public BeneficiaryMcpTools(QueryGateway queries) { this.queries = queries; }

    @Tool(name = "listBeneficiaries", description = "Liste les bénéficiaires enregistrés avec leur identité, leur RIB et leur type. Outil de consultation uniquement.")
    public List<BeneficiaryDto> listBeneficiaries() {
        log.info("Appel outil MCP : listBeneficiaries");
        return queries.query(new GetAllBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(BeneficiaryDto.class)).join();
    }

    @Tool(name = "getBeneficiaryById", description = "Recherche un bénéficiaire par son identifiant UUID et retourne ses informations, ou null s'il est introuvable. Consultation uniquement.")
    public BeneficiaryDto getBeneficiaryById(@ToolParam(description = "Identifiant UUID du bénéficiaire") UUID id) {
        log.info("Appel outil MCP : getBeneficiaryById");
        return queries.query(new GetBeneficiaryByIdQuery(id), BeneficiaryDto.class).join();
    }

    @Tool(name = "findBeneficiaryByRib", description = "Recherche le bénéficiaire associé au RIB indiqué et retourne ses informations, ou null si aucun résultat n'existe. Consultation uniquement.")
    public BeneficiaryDto findBeneficiaryByRib(@ToolParam(description = "RIB exact du bénéficiaire recherché") String rib) {
        log.info("Appel outil MCP : findBeneficiaryByRib");
        return queries.query(new GetBeneficiaryByRibQuery(rib), BeneficiaryDto.class).join();
    }
}
