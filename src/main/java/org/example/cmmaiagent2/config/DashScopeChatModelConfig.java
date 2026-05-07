package org.example.cmmaiagent2.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;

import javax.validation.Valid;

@Configuration
public class DashScopeChatModelConfig {

    @Value("${spring.ai.dashscope.api-key}")
    private String apiKey;


    @Bean
    public DashScopeApi dashScopeApi() {
       return DashScopeApi.builder()
               .apiKey(apiKey)
               .build();
    }


    /*
    * 配置DashScopeChatModel，设置重试模板为最大重试次数为3次
    *
    * */
    @Bean
    public DashScopeChatModel dashScopeChatModel(DashScopeApi dashScopeApi) {

        return DashScopeChatModel.builder()
                .dashScopeApi(dashScopeApi)
                .retryTemplate(RetryTemplate.builder().maxAttempts(3).build())
                .build();
    }


}
