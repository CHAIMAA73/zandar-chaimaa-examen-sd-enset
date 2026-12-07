# Architecture technique et diagramme de classes

## 1. Architecture technique

```mermaid
flowchart TB
    subgraph Clients
        WEB["Frontend Angular<br/>:4200"]
        MOB["Client mobile / Postman"]
    end

    GW["gateway-service<br/>Spring Cloud Gateway (réactive)<br/>:8888"]
    DISC["discovery-service<br/>Eureka Server<br/>:8761"]
    CONF["config-service<br/>Spring Cloud Config<br/>:9999"]

    subgraph Metier["Micro-services métier (CQRS + Event Sourcing)"]
        BEN["beneficiary-service<br/>:8081<br/>Command side + Query side<br/>Serveur MCP"]
        TRF["transfer-service<br/>:8082<br/>Command side + Query side<br/>Serveur MCP"]
    end

    BOT["chatbot-service<br/>:8083<br/>Agent IA Spring AI<br/>Client MCP"]
    LLM["LLM (OpenAI)"]
    AXON["Axon Server<br/>:8024 / :8124 (gRPC)<br/>Event Store + bus de messages"]
    DB1[("H2<br/>beneficiaries-db")]
    DB2[("H2<br/>transfers-db")]

    WEB --> GW
    MOB --> GW
    GW --> BEN
    GW --> TRF
    GW --> BOT
    BOT -- "MCP (lecture)" --> BEN
    BOT -- "MCP (lecture)" --> TRF
    BOT --> LLM
    BEN <-- "commandes / événements / requêtes" --> AXON
    TRF <-- "commandes / événements / requêtes" --> AXON
    BEN --> DB1
    TRF --> DB2
    BEN -. "enregistrement" .-> DISC
    TRF -. "enregistrement" .-> DISC
    BOT -. "enregistrement" .-> DISC
    GW -. "découverte" .-> DISC
    BEN -. "configuration" .-> CONF
    TRF -. "configuration" .-> CONF
    BOT -. "configuration" .-> CONF
```

| Composant | Port | Rôle |
|---|---|---|
| `gateway-service` | 8888 | Point d'entrée unique, routage réactif vers les micro-services |
| `discovery-service` | 8761 | Enregistrement et découverte des micro-services (Eureka) |
| `config-service` | 9999 | Configuration centralisée (Spring Cloud Config) |
| `beneficiary-service` | 8081 | Gestion des bénéficiaires (CQRS + Event Sourcing), outils MCP de lecture |
| `transfer-service` | 8082 | Gestion des virements et de leur état (CQRS + Event Sourcing), outils MCP de lecture |
| `chatbot-service` | 8083 | Assistant conversationnel (Spring AI), client MCP des services métier |
| Axon Server | 8024 / 8124 | Event Store et bus de commandes, d'événements et de requêtes |

**Flux CQRS dans chaque service métier :** contrôleur de commandes → `CommandGateway` → agrégat (règles métier) → événement → Event Store (Axon Server) → `EventHandler` → base de lecture H2 → `QueryHandler` ← `QueryGateway` ← contrôleur de requêtes.

## 2. Diagramme de classes global

```mermaid
classDiagram
    direction LR

    class BeneficiaryAggregate {
        <<Aggregate>>
        -String beneficiaryId
        -String firstName
        -String lastName
        -String rib
        -PersonType type
        +handle(CreateBeneficiaryCommand)
        +handle(UpdateBeneficiaryCommand)
        +on(BeneficiaryCreatedEvent)
        +on(BeneficiaryUpdatedEvent)
        -isRibValid(String rib) boolean
    }

    class Beneficiary {
        <<Entity - lecture>>
        -String id
        -String firstName
        -String lastName
        -String rib
        -PersonType type
    }

    class PersonType {
        <<enumeration>>
        PHYSIQUE
        MORALE
    }

    class TransferAggregate {
        <<Aggregate>>
        -String transferId
        -String beneficiaryId
        -String sourceRib
        -double amount
        -TransferType type
        -TransferStatus status
        +handle(CreateTransferCommand)
        +handle(ChangeTransferStatusCommand)
        +on(TransferCreatedEvent)
        +on(TransferStatusChangedEvent)
        -hasSufficientBalance(String rib, double amount) boolean
    }

    class Transfer {
        <<Entity - lecture>>
        -String id
        -String beneficiaryId
        -String sourceRib
        -double amount
        -String description
        -LocalDateTime date
        -TransferType type
        -TransferStatus status
    }

    class TransferType {
        <<enumeration>>
        NORMAL
        INSTANTANE
    }

    class TransferStatus {
        <<enumeration>>
        PENDING
        EXECUTED
        REJECTED
        CANCELED
        +canTransitionTo(TransferStatus) boolean
    }

    class BeneficiaryCreatedEvent
    class BeneficiaryUpdatedEvent
    class TransferCreatedEvent
    class TransferStatusChangedEvent

    BeneficiaryAggregate ..> BeneficiaryCreatedEvent : émet
    BeneficiaryAggregate ..> BeneficiaryUpdatedEvent : émet
    BeneficiaryCreatedEvent ..> Beneficiary : projeté dans
    Beneficiary --> PersonType

    TransferAggregate ..> TransferCreatedEvent : émet
    TransferAggregate ..> TransferStatusChangedEvent : émet
    TransferCreatedEvent ..> Transfer : projeté dans
    Transfer --> TransferType
    Transfer --> TransferStatus
    Transfer "*" --> "1" Beneficiary : beneficiaryId
```

## 3. Transitions d'état d'un virement

```mermaid
stateDiagram-v2
    [*] --> PENDING : création (montant > 100 DH, solde suffisant)
    PENDING --> EXECUTED : exécution
    PENDING --> REJECTED : rejet
    PENDING --> CANCELED : annulation par le client
    EXECUTED --> [*]
    REJECTED --> [*]
    CANCELED --> [*]
```

Un virement **instantané** passe directement de `PENDING` à `EXECUTED` dès sa création. Les états `EXECUTED`, `REJECTED` et `CANCELED` sont **finaux** : aucune transition n'est autorisée à partir d'eux.