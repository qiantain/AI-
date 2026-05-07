package org.example.cmmaiagent2.app;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import org.example.cmmaiagent2.advisor.ReReadingAdvisor;
import org.example.cmmaiagent2.rag.component.QueryRewriter;
import org.example.cmmaiagent2.rag.factory.LoveAppRagCustomAdvisorFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;

import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.milvus.MilvusVectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;



@Slf4j
@Component
public class DoctorApp {

    private static final String SYSTEM_PROMPT = "我正在开发【医疗专家】AI 对话应用，请你帮我编写设置给 AI 大模型的系统预设 Prompt 指令。要求让 AI 作为医疗专家，模拟真实病人咨询场景、多给用户一些引导性问题，不断深入了解用户，从而提供给用户更全面的建议，解决用户的问题。";

    private final ChatClient chatClient;



    /**
     * 初始化客户端
     *
     */
    public DoctorApp(DashScopeChatModel dashScopeChatModel, ChatMemory chatMemory, MilvusVectorStore vectorStore){

        // 增强多
        Advisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                // 查 = QuestionAnswerAdvisor
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .similarityThreshold(0.50)
                        .vectorStore(vectorStore)
                        .build())
                // 检索为空时，返回提示
                .queryAugmenter(ContextualQueryAugmenter.builder()
                        .allowEmptyContext(false)
                        .emptyContextPromptTemplate(PromptTemplate.builder().template("用户查询位于知识库之外。礼貌地告知用户您无法回答,告知他提问相关医疗问题不要提问其他的问题").build())
                        .build())
                // 相似性查询内容转换
                .queryTransformers(RewriteQueryTransformer.builder()
                        .chatClientBuilder(ChatClient.builder(dashScopeChatModel))
                        .targetSearchSystem("医疗专家")
                        .build())

                // 检索后文档监控、操作
                .documentPostProcessors((query, documents) -> {
                    System.out.println("Original query: " + query.text());
                    System.out.println("Retrieved documents: " + documents.size());
                    return documents;
                })
                .build();


        //初始化基于内存的对话记忆
        chatClient = ChatClient.builder(dashScopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        PromptChatMemoryAdvisor.builder(chatMemory).build(),
                        retrievalAugmentationAdvisor,
                        //自定义re-readAdvisor, 强调重读问题
                        new ReReadingAdvisor(),
                        new SimpleLoggerAdvisor()
                )
                .build();

    }

    /**
     * 基础对话(支出多轮对话记忆)
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message,String chatId){
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId)
                        .param(ChatMemory.CONVERSATION_ID, 10))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content:{}",content);
        return content;
    }

    /**
     * 快速定义类（java21）
     * @param title
     * @param suggestions
     */
    public record LoveReport(String title, List<String> suggestions){

    }


    /**
     * Ai 恋爱报告功能(支持结构化输出)
     * @param message
     * @param chatId
     * @return
     */
    public LoveReport doChatWithReport(String message,String chatId){
        LoveReport loveReport=chatClient
                .prompt()
                .system(SYSTEM_PROMPT+"每次对话后都要生成恋爱结果,标题为{用户名}的恋爱报告,内容为建议列表")
                .user(message)
                .advisors(spec->spec.param(ChatMemory.CONVERSATION_ID, chatId)
                        .param(ChatMemory.CONVERSATION_ID, 10))
                .call()
                .entity(LoveReport.class);
        log.info("loveReport:{}",loveReport);
        return loveReport;
    }

    @Resource
    private MilvusVectorStore milvusVectorStore;
    /**
     * RAG知识库增强回答
     * @param messages
     * @param chatId
     * @return
     */
    public String doChatWithRag(String messages,String chatId){
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(messages)
                .advisors(spec->spec.param(ChatMemory.CONVERSATION_ID,chatId)
                        .param(ChatMemory.CONVERSATION_ID,10))
                //应用知识库rag
                .advisors(new QuestionAnswerAdvisor(milvusVectorStore))
                .call()
                .chatResponse();
        String content=chatResponse.getResult().getOutput().getText();
        log.info("content:{}",content);
        return content;
    }

    @Resource
    private QueryRewriter queryRewriter;

    public String doChatWithQueryRewriter(String messages,String chatId){
        //查询重写
        String rewrittenMessage=queryRewriter.doQueryRewrite(messages);
        ChatResponse chatResponse=chatClient
                .prompt()
                .user(rewrittenMessage)
                .advisors(LoveAppRagCustomAdvisorFactory.createLoveAppRagCustomAdvisor(
                        milvusVectorStore,"已婚"
                ))
                .call()
                .chatResponse();
        return chatResponse.getResult().getOutput().getText();
    }

    /**
     * 调用工具
     */
    @Resource
    private ToolCallback[] allTools;

    public String doChatWithTool(String messages,String chatId){
        ChatResponse response=chatClient
                .prompt()
                .user(messages)
                .advisors(spec->spec.param(ChatMemory.CONVERSATION_ID,chatId)
                        .param(ChatMemory.CONVERSATION_ID,10))
                .advisors()
                .tools(allTools)
                .call()
                .chatResponse();
        String content=response.getResult().getOutput().getText();
        log.info("content:{}",content);
        return content;
    }

    /**
     * 调用MCP服务
     */
    private  ToolCallbackProvider toolCallbackProvider;

    public String doChatWithMcp(String messages,String chatId){
        ChatResponse chatResponse=chatClient
                .prompt()
                .user(messages)
                .advisors(spec->spec.param(ChatMemory.CONVERSATION_ID,chatId)
                        .param(ChatMemory.CONVERSATION_ID,10))
                .advisors()
                .tools(toolCallbackProvider)
                .call()
                .chatResponse();
        String content=chatResponse.getResult().getOutput().getText();
        log.info("content:{}",content);
        return content;
    }


    /**
     * 返回Flux响应式对象
     * @param message
     * @param chatId
     * @return
     */
    public Flux<String> doChatByStream(String message,String chatId){
        return chatClient
                .prompt()
                .user(message)
                .advisors(spec->spec.param(ChatMemory.CONVERSATION_ID,chatId)
                        .param(ChatMemory.CONVERSATION_ID,10))
                .stream()
                .content();
    }


}
