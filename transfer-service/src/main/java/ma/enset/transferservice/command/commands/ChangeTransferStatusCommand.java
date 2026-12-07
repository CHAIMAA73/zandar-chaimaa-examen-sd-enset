package ma.enset.transferservice.command.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.transferservice.common.enums.TransferStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @NoArgsConstructor @AllArgsConstructor
public class ChangeTransferStatusCommand {
    @TargetAggregateIdentifier
    private String transferId;
    private TransferStatus newStatus;
    private String reason;
}