package ma.enset.transferservice.query.dto;

import ma.enset.transferservice.common.enums.TransferStatus;
import ma.enset.transferservice.common.enums.TransferType;

public record TransferDTO(String id, String beneficiaryId, String sourceRib, double amount,
                          String description, String date, TransferType type, TransferStatus status) {
}