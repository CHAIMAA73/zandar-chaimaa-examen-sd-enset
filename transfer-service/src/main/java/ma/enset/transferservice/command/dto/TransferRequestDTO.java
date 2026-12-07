package ma.enset.transferservice.command.dto;

import ma.enset.transferservice.common.enums.TransferType;

public record TransferRequestDTO(String beneficiaryId, String sourceRib, double amount,
                                 String description, TransferType type) {
}