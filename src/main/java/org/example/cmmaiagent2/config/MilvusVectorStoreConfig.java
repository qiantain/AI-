package org.example.cmmaiagent2.config;

import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam;
import jakarta.annotation.Resource;
import org.example.cmmaiagent2.rag.factory.LoveAppDocumentLoader;
import org.springframework.ai.vectorstore.milvus.MilvusVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * 加载数据到向量数据库pg
 */
@Configuration
public class MilvusVectorStoreConfig {

    @Resource
    private LoveAppDocumentLoader loveAppDocumentLoader;

    @Bean
    public MilvusServiceClient MilvusServiceClient() {
        return new MilvusServiceClient(ConnectParam.newBuilder()
                .withDatabaseName("default")
                .withHost("192.168.175.128")
                .withPort(19530)
                .withConnectTimeout(1, TimeUnit.MINUTES)
                .build());
    }



    @Bean
    public MilvusVectorStore pgVectorVectorStore(MilvusServiceClient milvusServiceClient, DashScopeEmbeddingModel dashscopeEmbeddingModel){
        MilvusVectorStore vectorStore = MilvusVectorStore.builder(milvusServiceClient, dashscopeEmbeddingModel)
                .collectionName("sport_app")
                .iDFieldName("id")
                .metadataFieldName("metadata")
                .contentFieldName("content")
                .embeddingFieldName("vector")
                .build();
       /* //加载文档
        List<Document> documents = loveAppDocumentLoader.loadMarkdowns();
        //手动分批（每批最多 10 个文档）
        for (int i = 0; i < documents.size(); i += 10) {
            List<Document> batch = documents.subList(
                    i,
                    Math.min(i + 10, documents.size()) // 防止最后一批越界
            );
            vectorStore.add(batch); // 分批添加，避免单次批量过大
        }*/

        return vectorStore;
    }


}
