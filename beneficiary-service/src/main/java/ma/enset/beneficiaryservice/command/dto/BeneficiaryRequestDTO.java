package ma.enset.beneficiaryservice.command.dto;

import ma.enset.beneficiaryservice.common.enums.PersonType;

public record BeneficiaryRequestDTO(String firstName, String lastName, String rib, PersonType type) {
}