package org.example.langchain4j.aiservice

import dev.langchain4j.service.MemoryId
import dev.langchain4j.service.SystemMessage
import dev.langchain4j.service.UserMessage
import dev.langchain4j.service.spring.AiService
import kotlinx.coroutines.flow.Flow

@AiService
interface StreamingAssistant {

    @SystemMessage("You are a polite assistant")
    fun chat(@MemoryId conversationId: String, @UserMessage userMessage: String): Flow<String>
}
