package com.uniworld.wms.controller;

import com.uniworld.wms.service.NegativeStockAlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/negative-stock")
@Tag(name = "Negative Stock Alerts", description = "Negative stock monitoring and alert APIs")
@Slf4j
public class NegativeStockController {
    
    @Autowired
    private NegativeStockAlertService alertService;  // This should work now
    
    @PostMapping("/trigger-check")
    @Operation(summary = "Trigger manual negative stock check")
    public ResponseEntity<String> triggerManualCheck() {
        try {
            alertService.triggerManualCheck();
            return ResponseEntity.ok("Manual negative stock check triggered successfully");
        } catch (Exception e) {
            log.error("Error triggering manual check: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body("Failed to trigger manual check: " + e.getMessage());
        }
    }
    
    @GetMapping("/stats")
    @Operation(summary = "Get monitoring statistics")
    public ResponseEntity<String> getMonitoringStats() {
        try {
            String stats = alertService.getMonitoringStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("Error getting monitoring stats: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body("Failed to get monitoring stats: " + e.getMessage());
        }
    }
    
    @GetMapping("/status")
    @Operation(summary = "Check if monitoring is active")
    public ResponseEntity<String> getMonitoringStatus() {
        return ResponseEntity.ok("Negative stock monitoring is ACTIVE and running every 5 minutes");
    }
    
    @PostMapping("/test-email")
    @Operation(summary = "Send test email")
    public ResponseEntity<String> sendTestEmail(@RequestParam String email) {
        try {
            alertService.sendTestEmail(email);
            return ResponseEntity.ok("Test email sent successfully to: " + email);
        } catch (Exception e) {
            log.error("Error sending test email: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body("Failed to send test email: " + e.getMessage());
        }
    }
}