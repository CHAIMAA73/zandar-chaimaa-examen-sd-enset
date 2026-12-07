package ma.enset.beneficiaryservice.mcp;

import ma.enset.beneficiaryservice.query.dto.BeneficiaryDTO;
import ma.enset.beneficiaryservice.query.dto.BeneficiaryListDTO;
import ma.enset.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import ma.enset.beneficiaryservice.query.queries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

// Outils MCP : exposent uniquement la PARTIE LECTURE (QueryGateway) au chatbot
@Component
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    public BeneficiaryMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(name = "listBeneficiaries", description = "Retourne la liste de tous les beneficiaires (id, nom, prenom, RIB, type de personne)")
    public List<BeneficiaryDTO> listBeneficiaries() {
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(BeneficiaryListDTO.class)).join().beneficiaries();
    }

    @Tool(name = "getBeneficiaryById", description = "Retourne un beneficiaire a partir de son identifiant")
    public BeneficiaryDTO getBeneficiaryById(@ToolParam(description = "Identifiant du beneficiaire") String beneficiaryId) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(beneficiaryId),
                ResponseTypes.instanceOf(BeneficiaryDTO.class)).join();
    }

    @Tool(name = "searchBeneficiaries", description = "Recherche les beneficiaires dont le nom ou le prenom contient un mot cle")
    public List<BeneficiaryDTO> searchBeneficiaries(@ToolParam(description = "Mot cle (nom ou prenom)") String keyword) {
        return queryGateway.query(new SearchBeneficiariesQuery(keyword),
                ResponseTypes.instanceOf(BeneficiaryListDTO.class)).join().beneficiaries();
    }
}