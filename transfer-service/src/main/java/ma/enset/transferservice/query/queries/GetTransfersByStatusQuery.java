package ma.enset.transferservice.query.queries;

import ma.enset.transferservice.common.enums.TransferStatus;

public record GetTransfersByStatusQuery(TransferStatus status) {
}