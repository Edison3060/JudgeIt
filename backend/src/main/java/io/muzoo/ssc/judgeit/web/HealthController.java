package io.muzoo.ssc.judgeit.web;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    private final JdbcTemplate jdbc;

    public HealthController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record Status(String status) {}

    @GetMapping("/api/health")
    public ResponseEntity<Status> status() {
        try {
            Integer result = jdbc.queryForObject("SELECT 1", Integer.class);
            if (Integer.valueOf(1).equals(result)) {
                return ResponseEntity.ok(new Status("UP"));
            }
        } catch (DataAccessException ignored) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new Status("DOWN"));
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new Status("DOWN"));
    }
}
