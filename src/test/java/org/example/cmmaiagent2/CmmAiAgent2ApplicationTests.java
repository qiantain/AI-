package org.example.cmmaiagent2;

import jakarta.annotation.Resource;
import org.example.cmmaiagent2.agent.CmmManus;
import org.example.cmmaiagent2.app.DoctorApp;
import org.example.cmmaiagent2.rag.component.MultiQueryExpanderDemo;
import org.example.cmmaiagent2.rag.component.MyKeywordEnricher;
import org.example.cmmaiagent2.rag.component.MyTokenTextSplitter;
import org.example.cmmaiagent2.rag.factory.LoveAppDocumentLoader;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.vectorstore.milvus.MilvusVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

@SpringBootTest
class CmmAiAgent2ApplicationTests {
    @Resource
    private DoctorApp doctorApp;

    @Autowired
    private MilvusVectorStore milvusVectorStore;

    @Autowired
    private LoveAppDocumentLoader loveAppDocumentLoader;

    @Autowired
    private MyTokenTextSplitter myTokenTextSplitter;

    @Autowired
    private MyKeywordEnricher myKeywordEnricher;


    /*
    *
    * 测试加载文档
    * */
    @Test
    void loadMarkdowns(){
        // 加载文档
        List<Document> documents = loveAppDocumentLoader.loadMarkdowns();

        // 自主切分
        List<Document> splitDocuments = myTokenTextSplitter.splitCostomized(documents);

        // 自动补充关键词元信息
        List<Document> enrichedDocuments = myKeywordEnricher.enrichDocuments(splitDocuments);

        // 分批处理文档，每批不超过25个
        int batchSize = 10;
        for (int i = 0; i < enrichedDocuments.size(); i += batchSize) {
            int end = Math.min(i + batchSize, enrichedDocuments.size());
            List<Document> batch = enrichedDocuments.subList(i, end);
            milvusVectorStore.add(batch);
            // 可以添加适当的延迟，避免API调用过于频繁
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }




    @Test
    void doChatWithQueryRewriter() {
        String chatId = UUID.randomUUID().toString();
        String message = "我想谈恋爱";
        String answer =  doctorApp.doChatWithQueryRewriter(message, chatId);
        Assertions.assertNotNull(answer);
    }



}
