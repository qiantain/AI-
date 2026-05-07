package org.example.cmmaiagent2.config;

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configurable
public class RestClientConfig {



    /*
    * 配置RestClient，设置连接超时和读取超时为2分钟
    *
    * */
    @Bean
    RestClient restClient() {
        ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(Duration.ofMinutes(2))
                .withReadTimeout(Duration.ofMinutes(2)) ;
        return RestClient
                .builder()
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(settings))
                .build() ;
    }




}
