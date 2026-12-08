package org.example.langchain4j.aiservice

import dev.langchain4j.memory.chat.ChatMemoryProvider
import dev.langchain4j.memory.chat.MessageWindowChatMemory
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler
import dev.langchain4j.service.tool.ToolExecutionErrorHandler
import dev.langchain4j.store.memory.chat.InMemoryChatMemoryStore
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AssistantConfiguration {

    /**
     * Each conversation, identified by [dev.langchain4j.service.MemoryId], gets its own chat memory,
     * shared by [Assistant] and [StreamingAssistant]
     */
    @Bean
    fun chatMemoryProvider(): ChatMemoryProvider {
        val store = InMemoryChatMemoryStore()
        return ChatMemoryProvider { conversationId ->
            MessageWindowChatMemory.builder()
                .id(conversationId)
                .maxMessages(10)
                .chatMemoryStore(store)
                .build()
        }
    }

    @Bean
    fun toolArgumentsErrorHandler(): ToolArgumentsErrorHandler =
        ToolArgumentsErrorHandler.sendExceptionMessageToLlm()

    @Bean
    fun toolExecutionErrorHandler(): ToolExecutionErrorHandler =
        ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm()
}
