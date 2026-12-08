package org.example.langchain4j.aiservice

import kotlinx.coroutines.flow.Flow
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * This is an example of using an [dev.langchain4j.service.spring.AiService], a high-level LangChain4j API
 */
@RestController
class AssistantController(
    private val assistant: Assistant,
    private val streamingAssistant: StreamingAssistant
) {

    @GetMapping("/assistant")
    fun assistant(
        @RequestParam(value = "conversationId", defaultValue = "default") conversationId: String,
        @RequestParam(value = "message", defaultValue = "What is the time now?") message: String
    ): String {
        return assistant.chat(conversationId, message)
    }

    @GetMapping("/streamingAssistant", produces = ["text/plain;charset=UTF-8"])
    fun streamingAssistant(
        @RequestParam(value = "conversationId", defaultValue = "default") conversationId: String,
        @RequestParam(value = "message", defaultValue = "What is the time now?") message: String
    ): Flow<String> {
        return streamingAssistant.chat(conversationId, message)
    }
}
