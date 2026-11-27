package com.lsy.beautyappointment.controller;

import com.lsy.beautyappointment.common.R;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查接口。
 *
 * <p>用于验证服务与数据库连接是否正常，前端与部署脚本可以直接调用。</p>
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public R<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        try {
            Integer one = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            data.put("status", Integer.valueOf(1).equals(one) ? "UP" : "DOWN");
        } catch (Exception e) {
            data.put("status", "DOWN");
            data.put("dbError", e.getMessage());
        }
        data.put("application", "beauty-appointment");
        data.put("database", "beauty_appointment");
        data.put("time", LocalDateTime.now().format(FORMATTER));
        return R.ok(data);
    }
}
