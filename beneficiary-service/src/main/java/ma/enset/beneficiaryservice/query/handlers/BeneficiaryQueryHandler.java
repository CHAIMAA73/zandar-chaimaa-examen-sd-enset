package ma.enset.beneficiaryservice.query.handlers;

import ma.enset.beneficiaryservice.query.dto.BeneficiaryDTO;
import ma.enset.beneficiaryservice.query.dto.BeneficiaryListDTO;
import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import ma.enset.beneficiaryservice.query.queries.SearchBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository beneficiaryRepository;

    public BeneficiaryQueryHandler(BeneficiaryRepository beneficiaryRepository) {
        this.beneficiaryRepository = beneficiaryRepository;
    }

    @QueryHandler
    public BeneficiaryListDTO on(GetAllBeneficiariesQuery query) {
        return new BeneficiaryListDTO(beneficiaryRepository.findAll().stream().map(this::toDTO).toList());
    }

    @QueryHandler
    public BeneficiaryDTO on(GetBeneficiaryByIdQuery query) {
        return beneficiaryRepository.findById(query.beneficiaryId()).map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Beneficiaire introuvable : " + query.beneficiaryId()));
    }

    @QueryHandler
    public BeneficiaryListDTO on(SearchBeneficiariesQuery query) {
        return new BeneficiaryListDTO(beneficiaryRepository
                .findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase(query.keyword(), query.keyword())
                .stream().map(this::toDTO).toList());
    }

    private BeneficiaryDTO toDTO(Beneficiary b) {
        return new BeneficiaryDTO(b.getId(), b.getFirstName(), b.getLastName(), b.getRib(), b.getType());
    }
}