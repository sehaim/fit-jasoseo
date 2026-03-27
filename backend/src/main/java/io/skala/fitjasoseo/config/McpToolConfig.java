package io.skala.fitjasoseo.config;

import io.skala.fitjasoseo.mcp.CoverLetterMcpTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpToolConfig {

    @Bean
    ToolCallbackProvider coverLetterToolCallbackProvider(CoverLetterMcpTools coverLetterMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(coverLetterMcpTools)
                .build();
    }
}
