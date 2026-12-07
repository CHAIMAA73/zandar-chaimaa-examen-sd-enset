package ma.enset.beneficiaryservice.query.dto;

import java.util.List;

// Enveloppe la liste pour qu'Axon puisse la (de)serialiser en JSON via Axon Server
public record BeneficiaryListDTO(List<BeneficiaryDTO> beneficiaries) {
}