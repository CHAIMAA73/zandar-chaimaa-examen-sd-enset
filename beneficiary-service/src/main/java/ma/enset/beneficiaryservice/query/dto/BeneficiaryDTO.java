package ma.enset.beneficiaryservice.query.dto;

import ma.enset.beneficiaryservice.common.enums.PersonType;

public record BeneficiaryDTO(String id, String firstName, String lastName, String rib, PersonType type) {
}