package org.example.cmmaiagent2.tools.registration;

import org.example.cmmaiagent2.tools.*;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolRegistration {

    @Bean
    public ToolCallback[] allTools(){
        FileOperationTool fileOperationTool=new FileOperationTool();
        WebScrapingTool webScrapingTool=new WebScrapingTool();
        ResourceDownloadTool resourceDownloadTool=new ResourceDownloadTool();
        TerminalOperationTool2 terminalOperationTool2=new TerminalOperationTool2();
        PDFGenerationTool pdfGenerationTool=new PDFGenerationTool();
        TerminateTool terminateTool=new TerminateTool();


        return ToolCallbacks.from(
                fileOperationTool,
                webScrapingTool,
                resourceDownloadTool,
                terminalOperationTool2,
                pdfGenerationTool,
                terminateTool
        );
    }
}
