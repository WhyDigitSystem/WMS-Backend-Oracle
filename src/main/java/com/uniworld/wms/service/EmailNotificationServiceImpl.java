package com.uniworld.wms.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uniworld.wms.dto.NegativeStockRecordDTO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmailNotificationServiceImpl implements EmailNotificationService {
    
    @Autowired
    private EmailNotificationService emailNotificationService; // This is correct
    
    @Override
    public void sendNegativeStockAlert(List<NegativeStockRecordDTO> negativeStocks) {
        log.info("Forwarding to real email service");
        emailNotificationService.sendNegativeStockAlert(negativeStocks); // FIX: Use emailNotificationService
    }
    
    @Override
    public void sendErrorAlert(String errorMessage, Exception exception) {
        log.error("Error: {} - {}", errorMessage, exception.getMessage());
        emailNotificationService.sendErrorAlert(errorMessage, exception); // Forward this too
    }
    
    @Override
    public void sendMonitoringStatus(String status) {
        log.info("Status: {}", status);
        emailNotificationService.sendMonitoringStatus(status); // Forward this too
    }
    
    @Override
    public void sendTestEmail(String toEmail) {
        log.info("Test email would be sent to: {}", toEmail);
        emailNotificationService.sendTestEmail(toEmail); // Forward this too
    }
}