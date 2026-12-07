package ma.enset.transferservice.command.controllers;

import ma.enset.transferservice.command.commands.ChangeTransferStatusCommand;
import ma.enset.transferservice.command.commands.CreateTransferCommand;
import ma.enset.transferservice.command.dto.TransferRequestDTO;
import ma.enset.transferservice.common.enums.TransferStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/transfers/commands")
public class TransferCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public TransferCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody TransferRequestDTO request) {
        return commandGateway.send(new CreateTransferCommand(UUID.randomUUID().toString(),
                request.beneficiaryId(), request.sourceRib(), request.amount(),
                request.description(), request.type()));
    }

    @PutMapping("/{id}/execute")
    public CompletableFuture<Void> execute(@PathVariable String id) {
        return commandGateway.send(new ChangeTransferStatusCommand(id, TransferStatus.EXECUTED, "Execution du virement"));
    }

    @PutMapping("/{id}/reject")
    public CompletableFuture<Void> reject(@PathVariable String id, @RequestParam(defaultValue = "Rejete par la banque") String reason) {
        return commandGateway.send(new ChangeTransferStatusCommand(id, TransferStatus.REJECTED, reason));
    }

    @PutMapping("/{id}/cancel")
    public CompletableFuture<Void> cancel(@PathVariable String id) {
        return commandGateway.send(new ChangeTransferStatusCommand(id, TransferStatus.CANCELED, "Annule par le client"));
    }

    // Event Sourcing : historique des evenements d'un virement
    @GetMapping("/{id}/events")
    public List<Map<String, Object>> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(event -> Map.<String, Object>of(
                        "sequence", event.getSequenceNumber(),
                        "type", event.getPayloadType().getSimpleName(),
                        "timestamp", event.getTimestamp().toString(),
                        "payload", event.getPayload()))
                .toList();
    }
}