package org.example.langchain4j

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest(
    properties = [
        "langchain4j.open-ai.chat-model.api-key=test",
        "langchain4j.open-ai.streaming-chat-model.api-key=test",
    ]
)
class ApplicationTests {

    @Test
    fun contextLoads() {
    }
}
