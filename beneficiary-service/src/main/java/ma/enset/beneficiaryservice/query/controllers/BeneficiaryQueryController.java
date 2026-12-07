package ma.enset.beneficiaryservice.query.controllers;

import ma.enset.beneficiaryservice.query.dto.BeneficiaryDTO;
import ma.enset.beneficiaryservice.query.dto.BeneficiaryListDTO;
import ma.enset.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import ma.enset.beneficiaryservice.query.queries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<BeneficiaryDTO> all() {
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(BeneficiaryListDTO.class)).join().beneficiaries();
    }

    @GetMapping("/{id}")
    public BeneficiaryDTO byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(BeneficiaryDTO.class)).join();
    }

    @GetMapping("/search")
    public List<BeneficiaryDTO> search(@RequestParam String keyword) {
        return queryGateway.query(new SearchBeneficiariesQuery(keyword),
                ResponseTypes.instanceOf(BeneficiaryListDTO.class)).join().beneficiaries();
    }
}