package ma.enset.bank.transfer.query.mcp;

import ma.enset.bank.transfer.coreapi.*;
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
public class TransferMcpTools {
    private static final Logger log = LoggerFactory.getLogger(TransferMcpTools.class);
    private final QueryGateway queries;

    public TransferMcpTools(QueryGateway queries) { this.queries = queries; }

    @Tool(name = "listTransfers", description = "Liste les virements connus avec leur montant, compte source, bénéficiaire, date, type et statut. Outil de consultation uniquement.")
    public List<TransferDto> listTransfers() {
        log.info("Appel outil MCP : listTransfers");
        return queries.query(new GetAllTransfersQuery(), ResponseTypes.multipleInstancesOf(TransferDto.class)).join();
    }

    @Tool(name = "getTransferById", description = "Recherche un virement par son identifiant UUID et retourne ses détails, ou null s'il est introuvable. Consultation uniquement.")
    public TransferDto getTransferById(@ToolParam(description = "Identifiant UUID du virement") UUID id) {
        log.info("Appel outil MCP : getTransferById");
        return queries.query(new GetTransferByIdQuery(id), TransferDto.class).join();
    }

    @Tool(name = "listTransfersByStatus", description = "Liste les virements correspondant au statut demandé : PENDING, EXECUTED, REJECTED ou CANCELED. Consultation uniquement.")
    public List<TransferDto> listTransfersByStatus(@ToolParam(description = "Statut recherché : PENDING, EXECUTED, REJECTED ou CANCELED") TransferStatus status) {
        log.info("Appel outil MCP : listTransfersByStatus");
        return queries.query(new GetTransfersByStatusQuery(status), ResponseTypes.multipleInstancesOf(TransferDto.class)).join();
    }

    @Tool(name = "listTransfersByBeneficiary", description = "Liste les virements associés à l'identifiant UUID du bénéficiaire. Consultation uniquement.")
    public List<TransferDto> listTransfersByBeneficiary(@ToolParam(description = "Identifiant UUID du bénéficiaire") UUID beneficiaryId) {
        log.info("Appel outil MCP : listTransfersByBeneficiary");
        return queries.query(new GetTransfersByBeneficiaryQuery(beneficiaryId), ResponseTypes.multipleInstancesOf(TransferDto.class)).join();
    }
}
