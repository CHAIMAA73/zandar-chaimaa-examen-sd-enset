package ma.enset.beneficiaryservice.command.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.beneficiaryservice.common.enums.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @NoArgsConstructor @AllArgsConstructor
public class CreateBeneficiaryCommand {
    @TargetAggregateIdentifier
    private String beneficiaryId;
    private String firstName;
    private String lastName;
    private String rib;
    private PersonType type;
}