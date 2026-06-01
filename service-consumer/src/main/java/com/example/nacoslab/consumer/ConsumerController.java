package com.example.nacoslab.consumer;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RefreshScope
@RestController
public class ConsumerController {

    private final RestTemplate restTemplate;

    @Value("${lab.consumer.prefix:Consumer default prefix}")
    private String prefix;

    public ConsumerController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/api/consumer/hello")
    public Map<String, Object> hello() {
        Object providerResponse = restTemplate.getForObject(
                "http://service-provider/api/provider/hello",
                Object.class
        );

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("service", "service-consumer");
        result.put("prefix", prefix);
        result.put("provider", providerResponse);
        result.put("time", LocalDateTime.now().toString());
        return result;
    }
}
