package org.learningfromexperience.backoffice.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoDataController {

    private final DemoDataService demoData;

    public DemoDataController(DemoDataService demoData) {
        this.demoData = demoData;
    }

    /** 200 READY once the demo data has been loaded at start-up, 503 INITIALIZING before that. */
    @GetMapping("/api/demo/ready")
    public ResponseEntity<Readiness> ready() {
        return demoData.isLoaded()
                ? ResponseEntity.ok(new Readiness("READY"))
                : ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new Readiness("INITIALIZING"));
    }

    @PostMapping("/api/demo/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() {
        demoData.reset();
    }

    public record Readiness(String status) {
    }
}
