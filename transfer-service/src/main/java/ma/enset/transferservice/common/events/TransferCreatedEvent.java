package ma.enset.transferservice.common.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ma.enset.transferservice.common.enums.TransferStatus;
import ma.enset.transferservice.common.enums.TransferType;

@Getter @NoArgsConstructor @AllArgsConstructor @ToString
public class TransferCreatedEvent {
    private String transferId;
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private String description;
    private String date;
    private TransferType type;
    private TransferStatus status;
}