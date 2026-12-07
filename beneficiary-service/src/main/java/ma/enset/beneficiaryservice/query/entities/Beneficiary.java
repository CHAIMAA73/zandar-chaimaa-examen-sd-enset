package ma.enset.beneficiaryservice.query.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.beneficiaryservice.common.enums.PersonType;

// Modele de lecture (projection des evenements)
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Beneficiary {
    @Id
    private String id;
    private String firstName;
    private String lastName;
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType type;
}