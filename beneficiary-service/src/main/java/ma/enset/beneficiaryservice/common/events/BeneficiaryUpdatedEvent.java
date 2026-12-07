package ma.enset.beneficiaryservice.common.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ma.enset.beneficiaryservice.common.enums.PersonType;

@Getter @NoArgsConstructor @AllArgsConstructor @ToString
public class BeneficiaryUpdatedEvent {
    private String beneficiaryId;
    private String firstName;
    private String lastName;
    private String rib;
    private PersonType type;
}