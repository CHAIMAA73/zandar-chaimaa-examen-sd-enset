package ma.enset.beneficiaryservice.command.controllers;

import ma.enset.beneficiaryservice.command.commands.CreateBeneficiaryCommand;
import ma.enset.beneficiaryservice.command.commands.UpdateBeneficiaryCommand;
import ma.enset.beneficiaryservice.command.dto.BeneficiaryRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaries/commands")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public BeneficiaryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody BeneficiaryRequestDTO request) {
        return commandGateway.send(new CreateBeneficiaryCommand(UUID.randomUUID().toString(),
                request.firstName(), request.lastName(), request.rib(), request.type()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @RequestBody BeneficiaryRequestDTO request) {
        return commandGateway.send(new UpdateBeneficiaryCommand(id,
                request.firstName(), request.lastName(), request.rib(), request.type()));
    }

    // Event Sourcing : historique des evenements d'un beneficiaire (Event Store)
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