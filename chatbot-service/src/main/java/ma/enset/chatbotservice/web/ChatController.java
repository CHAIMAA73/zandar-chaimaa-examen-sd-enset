package ma.enset.chatbotservice.web;

import ma.enset.chatbotservice.agents.BankAgent;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final BankAgent bankAgent;
    private final ToolCallbackProvider mcpTools;

    public ChatController(BankAgent bankAgent, ToolCallbackProvider mcpTools) {
        this.bankAgent = bankAgent;
        this.mcpTools = mcpTools;
    }

    // Exemple : /api/chat?query=Quels sont mes beneficiaires ?
    @GetMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(@RequestParam String query,
                       @RequestParam(defaultValue = "default") String conversationId) {
        return bankAgent.ask(query, conversationId);
    }

    // Outils MCP decouverts sur beneficiary-service et transfer-service
    @GetMapping("/tools")
    public List<Map<String, String>> tools() {
        return Arrays.stream(mcpTools.getToolCallbacks())
                .map(t -> Map.of("name", t.getToolDefinition().name(),
                        "description", t.getToolDefinition().description()))
                .toList();
    }
}