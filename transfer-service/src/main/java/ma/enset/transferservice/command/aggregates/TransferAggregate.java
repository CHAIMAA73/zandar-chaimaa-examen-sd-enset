package ma.enset.transferservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.transferservice.command.commands.ChangeTransferStatusCommand;
import ma.enset.transferservice.command.commands.CreateTransferCommand;
import ma.enset.transferservice.common.enums.TransferStatus;
import ma.enset.transferservice.common.enums.TransferType;
import ma.enset.transferservice.common.events.TransferCreatedEvent;
import ma.enset.transferservice.common.events.TransferStatusChangedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDateTime;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@NoArgsConstructor
public class TransferAggregate {

    private static final double MIN_AMOUNT = 100;

    @AggregateIdentifier
    private String transferId;
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private TransferType type;
    private TransferStatus status;

    // ===== Decision : creation d'un virement =====
    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.getBeneficiaryId() == null || command.getBeneficiaryId().isBlank()) {
            throw new IllegalArgumentException("Le beneficiaire est obligatoire");
        }
        if (command.getType() == null) {
            throw new IllegalArgumentException("Le type de virement (NORMAL ou INSTANTANE) est obligatoire");
        }
        if (command.getAmount() <= MIN_AMOUNT) {
            throw new IllegalArgumentException("Le montant doit etre strictement superieur a " + MIN_AMOUNT + " DH");
        }
        if (!hasSufficientBalance(command.getSourceRib(), command.getAmount())) {
            throw new IllegalStateException("Solde insuffisant sur le compte " + command.getSourceRib()
                    + " pour un virement de " + command.getAmount() + " DH");
        }
        apply(new TransferCreatedEvent(command.getTransferId(), command.getBeneficiaryId(),
                command.getSourceRib(), command.getAmount(), command.getDescription(),
                LocalDateTime.now().toString(), command.getType(), TransferStatus.PENDING));

        // Un virement instantane est execute immediatement
        if (command.getType() == TransferType.INSTANTANE) {
            apply(new TransferStatusChangedEvent(command.getTransferId(), TransferStatus.PENDING,
                    TransferStatus.EXECUTED, "Virement instantane execute automatiquement"));
        }
    }

    // ===== Decision : changement d'etat (transitions autorisees) =====
    @CommandHandler
    public void handle(ChangeTransferStatusCommand command) {
        if (!status.canTransitionTo(command.getNewStatus())) {
            throw new IllegalStateException("Transition interdite : " + status + " -> " + command.getNewStatus()
                    + " (transitions autorisees depuis " + status + " : " + status.allowedTransitions() + ")");
        }
        apply(new TransferStatusChangedEvent(transferId, status, command.getNewStatus(), command.getReason()));
    }

    // ===== Evolution =====
    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.transferId = event.getTransferId();
        this.beneficiaryId = event.getBeneficiaryId();
        this.sourceRib = event.getSourceRib();
        this.amount = event.getAmount();
        this.type = event.getType();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(TransferStatusChangedEvent event) {
        this.status = event.getToStatus();
    }

    /**
     * Simule l'appel au service bancaire qui fournit le solde du compte source (POC).
     * Solde simule : 20 000 DH ; un RIB qui commence par 999 a un solde de 0 DH.
     */
    private boolean hasSufficientBalance(String rib, double amount) {
        if (rib == null || rib.isBlank()) {
            return false;
        }
        double balance = rib.startsWith("999") ? 0 : 20_000;
        return balance >= amount;
    }
}