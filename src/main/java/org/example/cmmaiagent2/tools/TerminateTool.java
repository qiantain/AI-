package org.example.cmmaiagent2.tools;

import org.springframework.ai.tool.annotation.Tool;

public class TerminateTool {

    @Tool(description = """  
            当满足请求或助手无法继续执行任务时终止交互。 
            “完成所有任务后，调用此工具结束工作。
            """)
    public String doTerminate() {
        return "任务结束";
    }
}

