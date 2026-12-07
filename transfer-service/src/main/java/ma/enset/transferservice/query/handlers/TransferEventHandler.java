package ma.enset.transferservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.enset.transferservice.common.events.TransferCreatedEvent;
import ma.enset.transferservice.common.events.TransferStatusChangedEvent;
import ma.enset.transferservice.query.entities.Transfer;
import ma.enset.transferservice.query.repositories.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@Transactional
@Slf4j
public class TransferEventHandler {

    private final TransferRepository transferRepository;

    public TransferEventHandler(TransferRepository transferRepository) {
        this.transferRepository = transferRepository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        log.info("Projection : {}", event);
        transferRepository.save(Transfer.builder()
                .id(event.getTransferId())
                .beneficiaryId(event.getBeneficiaryId())
                .sourceRib(event.getSourceRib())
                .amount(event.getAmount())
                .description(event.getDescription())
                .date(LocalDateTime.parse(event.getDate()))
                .type(event.getType())
                .status(event.getStatus())
                .build());
    }

    @EventHandler
    public void on(TransferStatusChangedEvent event) {
        log.info("Projection : {}", event);
        Transfer transfer = transferRepository.findById(event.getTransferId()).orElseThrow();
        transfer.setStatus(event.getToStatus());
        transferRepository.save(transfer);
    }
}