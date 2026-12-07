package ma.enset.chatbotservice.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

// Agent IA : LLM (raisonnement) + outils MCP de lecture des services metier + memoire de conversation
@Service
public class BankAgent {

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant virtuel de la banque. Tu aides les clients a consulter
            leurs beneficiaires et leurs virements.
            Pour obtenir les donnees, utilise TOUJOURS les outils disponibles
            (liste des beneficiaires, recherche d'un beneficiaire, liste des virements,
            virements par beneficiaire ou par etat).
            Tu n'as acces qu'en LECTURE : tu ne peux ni creer ni modifier de donnees.
            Presente les resultats clairement (listes ou tableaux) et reponds dans la langue de l'utilisateur.
            Si la question ne concerne pas les beneficiaires ou les virements, reponds poliment
            que tu ne traites que ces sujets.
            """;

    private final ChatClient chatClient;

    public BankAgent(ChatClient.Builder builder, ChatMemory chatMemory, ToolCallbackProvider mcpTools) {
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(mcpTools)
                .build();
    }

    public String ask(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
}