package com.example.nacoslab.provider;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RefreshScope
@RestController
public class ProviderController {

    @Value("${lab.provider.message:Provider default message}")
    private String message;

    @GetMapping("/api/provider/hello")
    public Map<String, Object> hello() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("service", "service-provider");
        result.put("message", message);
        result.put("time", LocalDateTime.now().toString());
        return result;
    }
}
