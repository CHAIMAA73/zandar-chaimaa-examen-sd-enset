package ma.enset.transferservice.query.handlers;

import ma.enset.transferservice.query.dto.TransferDTO;
import ma.enset.transferservice.query.dto.TransferListDTO;
import ma.enset.transferservice.query.entities.Transfer;
import ma.enset.transferservice.query.queries.GetAllTransfersQuery;
import ma.enset.transferservice.query.queries.GetTransferByIdQuery;
import ma.enset.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.queries.GetTransfersByStatusQuery;
import ma.enset.transferservice.query.repositories.TransferRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional(readOnly = true)
public class TransferQueryHandler {

    private final TransferRepository transferRepository;

    public TransferQueryHandler(TransferRepository transferRepository) {
        this.transferRepository = transferRepository;
    }

    @QueryHandler
    public TransferListDTO on(GetAllTransfersQuery query) {
        return toList(transferRepository.findAll());
    }

    @QueryHandler
    public TransferDTO on(GetTransferByIdQuery query) {
        return transferRepository.findById(query.transferId()).map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Virement introuvable : " + query.transferId()));
    }

    @QueryHandler
    public TransferListDTO on(GetTransfersByBeneficiaryQuery query) {
        return toList(transferRepository.findByBeneficiaryId(query.beneficiaryId()));
    }

    @QueryHandler
    public TransferListDTO on(GetTransfersByStatusQuery query) {
        return toList(transferRepository.findByStatus(query.status()));
    }

    private TransferListDTO toList(List<Transfer> transfers) {
        return new TransferListDTO(transfers.stream().map(this::toDTO).toList());
    }

    private TransferDTO toDTO(Transfer t) {
        return new TransferDTO(t.getId(), t.getBeneficiaryId(), t.getSourceRib(), t.getAmount(),
                t.getDescription(), String.valueOf(t.getDate()), t.getType(), t.getStatus());
    }
}