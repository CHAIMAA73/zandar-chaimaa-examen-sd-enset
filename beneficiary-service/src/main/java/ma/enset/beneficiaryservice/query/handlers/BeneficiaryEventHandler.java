package ma.enset.beneficiaryservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.enset.beneficiaryservice.common.events.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.common.events.BeneficiaryUpdatedEvent;
import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Projection : les evenements de l'Event Store mettent a jour la base de lecture
@Component
@Transactional
@Slf4j
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository beneficiaryRepository;

    public BeneficiaryEventHandler(BeneficiaryRepository beneficiaryRepository) {
        this.beneficiaryRepository = beneficiaryRepository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        log.info("Projection : {}", event);
        beneficiaryRepository.save(Beneficiary.builder()
                .id(event.getBeneficiaryId())
                .firstName(event.getFirstName())
                .lastName(event.getLastName())
                .rib(event.getRib())
                .type(event.getType())
                .build());
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        log.info("Projection : {}", event);
        Beneficiary beneficiary = beneficiaryRepository.findById(event.getBeneficiaryId()).orElseThrow();
        beneficiary.setFirstName(event.getFirstName());
        beneficiary.setLastName(event.getLastName());
        beneficiary.setRib(event.getRib());
        beneficiary.setType(event.getType());
        beneficiaryRepository.save(beneficiary);
    }
}