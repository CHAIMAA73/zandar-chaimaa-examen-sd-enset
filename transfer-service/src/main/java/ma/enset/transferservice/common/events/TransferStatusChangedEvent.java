package ma.enset.transferservice.common.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ma.enset.transferservice.common.enums.TransferStatus;

@Getter @NoArgsConstructor @AllArgsConstructor @ToString
public class TransferStatusChangedEvent {
    private String transferId;
    private TransferStatus fromStatus;
    private TransferStatus toStatus;
    private String reason;
}