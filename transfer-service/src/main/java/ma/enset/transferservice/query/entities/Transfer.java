package ma.enset.transferservice.query.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.transferservice.common.enums.TransferStatus;
import ma.enset.transferservice.common.enums.TransferType;

import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private String description;
    private LocalDateTime date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
}