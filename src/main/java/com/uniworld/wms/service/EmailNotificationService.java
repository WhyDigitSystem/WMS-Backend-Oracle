package com.uniworld.wms.service;

import com.uniworld.wms.dto.NegativeStockRecordDTO;

import java.util.List;

public interface EmailNotificationService {
    void sendNegativeStockAlert(List<NegativeStockRecordDTO> negativeStocks);
    void sendErrorAlert(String errorMessage, Exception exception);
    void sendMonitoringStatus(String status);
    void sendTestEmail(String toEmail);
}