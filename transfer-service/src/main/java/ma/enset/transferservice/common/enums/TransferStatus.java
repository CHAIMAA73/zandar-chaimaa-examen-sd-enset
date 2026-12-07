package ma.enset.transferservice.common.enums;

import java.util.Set;

// Etats d'un virement et transitions autorisees par les regles metier
public enum TransferStatus {
    PENDING, EXECUTED, REJECTED, CANCELED;

    public Set<TransferStatus> allowedTransitions() {
        return switch (this) {
            case PENDING -> Set.of(EXECUTED, REJECTED, CANCELED);
            case EXECUTED, REJECTED, CANCELED -> Set.of(); // etats finaux
        };
    }

    public boolean canTransitionTo(TransferStatus target) {
        return allowedTransitions().contains(target);
    }
}