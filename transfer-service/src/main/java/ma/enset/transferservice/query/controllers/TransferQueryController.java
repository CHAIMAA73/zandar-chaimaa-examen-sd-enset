package ma.enset.transferservice.query.controllers;

import ma.enset.transferservice.common.enums.TransferStatus;
import ma.enset.transferservice.query.dto.TransferDTO;
import ma.enset.transferservice.query.dto.TransferListDTO;
import ma.enset.transferservice.query.queries.GetAllTransfersQuery;
import ma.enset.transferservice.query.queries.GetTransferByIdQuery;
import ma.enset.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.queries.GetTransfersByStatusQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<TransferDTO> all() {
        return queryGateway.query(new GetAllTransfersQuery(),
                ResponseTypes.instanceOf(TransferListDTO.class)).join().transfers();
    }

    @GetMapping("/{id}")
    public TransferDTO byId(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(TransferDTO.class)).join();
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public List<TransferDTO> byBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.instanceOf(TransferListDTO.class)).join().transfers();
    }

    @GetMapping("/status/{status}")
    public List<TransferDTO> byStatus(@PathVariable TransferStatus status) {
        return queryGateway.query(new GetTransfersByStatusQuery(status),
                ResponseTypes.instanceOf(TransferListDTO.class)).join().transfers();
    }
}