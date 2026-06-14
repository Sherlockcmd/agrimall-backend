package com.agrimall.controller;

import com.agrimall.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>(2);
        data.put("status", "UP");
        data.put("app", "agrimall-backend");
        return Result.ok(data);
    }
}
