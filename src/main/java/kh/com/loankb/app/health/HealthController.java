package kh.com.loankb.app.health;

import java.util.Map;

import kh.com.loankb.app.health.mapper.DbHealthMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final DbHealthMapper mapper;

    public HealthController(DbHealthMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping
    public Map<String, Object> health() {
        return Map.of("status", "UP");
    }

    @GetMapping("/db")
    public Map<String, Object> db() {
        return Map.of(
                "status", mapper.ping() == 1 ? "UP" : "DOWN",
                "schema", mapper.currentSchema());
    }
}
