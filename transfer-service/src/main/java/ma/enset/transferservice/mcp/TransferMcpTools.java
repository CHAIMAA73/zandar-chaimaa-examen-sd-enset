package ma.enset.transferservice.mcp;

import ma.enset.transferservice.common.enums.TransferStatus;
import ma.enset.transferservice.query.dto.TransferDTO;
import ma.enset.transferservice.query.dto.TransferListDTO;
import ma.enset.transferservice.query.queries.GetAllTransfersQuery;
import ma.enset.transferservice.query.queries.GetTransferByIdQuery;
import ma.enset.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.queries.GetTransfersByStatusQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

// Outils MCP : partie LECTURE des virements, exposee au chatbot
@Component
public class TransferMcpTools {

    private final QueryGateway queryGateway;

    public TransferMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(name = "listTransfers", description = "Retourne la liste de tous les virements (montant, beneficiaire, type, etat, date)")
    public List<TransferDTO> listTransfers() {
        return queryGateway.query(new GetAllTransfersQuery(),
                ResponseTypes.instanceOf(TransferListDTO.class)).join().transfers();
    }

    @Tool(name = "getTransferById", description = "Retourne un virement a partir de son identifiant")
    public TransferDTO getTransferById(@ToolParam(description = "Identifiant du virement") String transferId) {
        return queryGateway.query(new GetTransferByIdQuery(transferId),
                ResponseTypes.instanceOf(TransferDTO.class)).join();
    }

    @Tool(name = "getTransfersByBeneficiary", description = "Retourne les virements envoyes a un beneficiaire (identifiant du beneficiaire)")
    public List<TransferDTO> getTransfersByBeneficiary(@ToolParam(description = "Identifiant du beneficiaire") String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.instanceOf(TransferListDTO.class)).join().transfers();
    }

    @Tool(name = "getTransfersByStatus", description = "Retourne les virements dans un etat donne : PENDING, EXECUTED, REJECTED ou CANCELED")
    public List<TransferDTO> getTransfersByStatus(@ToolParam(description = "Etat : PENDING, EXECUTED, REJECTED ou CANCELED") TransferStatus status) {
        return queryGateway.query(new GetTransfersByStatusQuery(status),
                ResponseTypes.instanceOf(TransferListDTO.class)).join().transfers();
    }
}