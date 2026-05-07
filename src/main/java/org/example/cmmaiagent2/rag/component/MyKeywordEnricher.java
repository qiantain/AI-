package org.example.cmmaiagent2.rag.component;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import jakarta.annotation.Resource;
import org.example.cmmaiagent2.rag.factory.LoveAppDocumentLoader;
import org.springframework.ai.document.Document;

import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MyKeywordEnricher {
    @Resource
    private LoveAppDocumentLoader loveAppDocumentLoader;

    @Resource
    private DashScopeChatModel dashscopeChatModel;

    /**
     * 基于Ai生成元信息,自动解析关键词添加到元信息
     * @param documents
     * @return
     */
    public List<Document> enrichDocuments(List<Document> documents){
        KeywordMetadataEnricher enricher = new KeywordMetadataEnricher(this.dashscopeChatModel,5);
        return enricher.apply(documents);
    }

}
