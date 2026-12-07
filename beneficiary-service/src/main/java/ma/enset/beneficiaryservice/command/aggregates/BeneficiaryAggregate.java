package ma.enset.beneficiaryservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.beneficiaryservice.command.commands.CreateBeneficiaryCommand;
import ma.enset.beneficiaryservice.command.commands.UpdateBeneficiaryCommand;
import ma.enset.beneficiaryservice.common.enums.PersonType;
import ma.enset.beneficiaryservice.common.events.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.common.events.BeneficiaryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@NoArgsConstructor
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String beneficiaryId;
    private String firstName;
    private String lastName;
    private String rib;
    private PersonType type;

    // ===== Decision : creation d'un beneficiaire =====
    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        checkBusinessRules(command.getFirstName(), command.getLastName(), command.getRib(), command.getType());
        apply(new BeneficiaryCreatedEvent(command.getBeneficiaryId(), command.getFirstName(),
                command.getLastName(), command.getRib(), command.getType()));
    }

    // ===== Decision : modification d'un beneficiaire =====
    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        checkBusinessRules(command.getFirstName(), command.getLastName(), command.getRib(), command.getType());
        apply(new BeneficiaryUpdatedEvent(command.getBeneficiaryId(), command.getFirstName(),
                command.getLastName(), command.getRib(), command.getType()));
    }

    // ===== Evolution : mise a jour de l'etat a partir des evenements =====
    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.beneficiaryId = event.getBeneficiaryId();
        this.firstName = event.getFirstName();
        this.lastName = event.getLastName();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.firstName = event.getFirstName();
        this.lastName = event.getLastName();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    // ===== Regles metier =====
    private void checkBusinessRules(String firstName, String lastName, String rib, PersonType type) {
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Le nom du beneficiaire est obligatoire");
        }
        if (type == null) {
            throw new IllegalArgumentException("Le type de personne (PHYSIQUE ou MORALE) est obligatoire");
        }
        if (type == PersonType.PHYSIQUE && (firstName == null || firstName.isBlank())) {
            throw new IllegalArgumentException("Le prenom est obligatoire pour une personne physique");
        }
        if (!isRibValid(rib)) {
            throw new IllegalArgumentException("RIB invalide : " + rib + " (24 chiffres attendus)");
        }
    }

    /**
     * Simule l'appel au service REST de validation des RIB (POC).
     * Un RIB marocain est valide s'il contient exactement 24 chiffres
     * et ne commence pas par 000 (code banque inexistant).
     */
    private boolean isRibValid(String rib) {
        if (rib == null) {
            return false;
        }
        String cleanRib = rib.replace(" ", "");
        return cleanRib.matches("\\d{24}") && !cleanRib.startsWith("000");
    }
}