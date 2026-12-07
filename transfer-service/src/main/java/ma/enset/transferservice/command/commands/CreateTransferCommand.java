package ma.enset.transferservice.command.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.transferservice.common.enums.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @NoArgsConstructor @AllArgsConstructor
public class CreateTransferCommand {
    @TargetAggregateIdentifier
    private String transferId;
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private String description;
    private TransferType type;
}