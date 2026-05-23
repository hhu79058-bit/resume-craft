package com.resume.controller;

import com.resume.common.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/test")
    public R<Map<String, String>> test() {
        return R.ok(Map.of(
                "message", "后端服务运行正常",
                "version", "1.0.0"
        ));
    }
}
