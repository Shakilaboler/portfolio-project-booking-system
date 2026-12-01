package com.kenzie.appserver.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Simple liveness check at the root path. */
@RestController
public class BaseController {

    @GetMapping("/")
    public ResponseEntity<Map<String, String>> getServiceName() {
        return ResponseEntity.ok(Map.of("service", "hustle-hospital-booking", "status", "UP"));
    }
}
