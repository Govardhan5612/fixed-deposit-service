package com.govardhan.fixeddeposit.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class BankClientConfig {
    @Bean
    public RestClient fakeBankClient(
            @Value("${fake-bank.base-url}") String baseUrl,
            @Value("${fake-bank.connect-timeout}") int connectionTimeout,
            @Value("${fake-bank.read-timeout}") int readTimeout
    ){
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setReadTimeout(readTimeout);
        requestFactory.setConnectTimeout(connectionTimeout);

        return RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }
}
