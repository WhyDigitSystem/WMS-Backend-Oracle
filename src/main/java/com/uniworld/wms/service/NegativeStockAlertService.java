package com.uniworld.wms.service;

import com.uniworld.wms.config.EmailAlertProperties;
import com.uniworld.wms.dto.NegativeStockRecordDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class NegativeStockAlertService {
    
    private static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final AtomicInteger checkCounter = new AtomicInteger(0);
    
    @Autowired
    private DataSource dataSource;
    
    @Autowired
    private EmailNotificationService emailNotificationService;
    
    @Autowired
    private EmailAlertProperties emailProperties;
    
    // SQL Query
    private static final String NEGATIVE_STOCK_QUERY = 
        "SELECT 'WMS' as app, branchcode, client, partno, partdesc, batchno, pallet, sku, grnno, " +
        "       grndate, status, expdate, NULL as sloc, SUM(sqty) as sqty " +
        "FROM stockdetail@db_wms_link " +
        "WHERE branchcode <> 'MUMW' " +
        "GROUP BY branchcode, client, partno, partdesc, batchno, pallet, sku, grnno, " +
        "         grndate, status, expdate " +
        "HAVING SUM(sqty) < 0 " +
        "UNION ALL " +
        "SELECT 'MWMS' as app, branchcode, client, partno, partdesc, batchno, pallet, sku, grnno, " +
        "       grndate, status, expdate, sloc, SUM(sqty) as sqty " +
        "FROM stockdetail@db_mwms_link " +
        "WHERE branchcode = 'DELW' " +
        "GROUP BY branchcode, client, partno, partdesc, batchno, pallet, sku, grnno, " +
        "         grndate, status, expdate, sloc " +
        "HAVING SUM(sqty) < 0 " +
        "ORDER BY app, branchcode, client, partno";
    
    /**
     * Scheduled task - Every 5 minutes
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void checkNegativeStockEvery5Minutes() {
        if (!emailProperties.isEnabled()) {
            log.info("Negative stock monitoring is disabled");
            return;
        }
        
        int checkNumber = checkCounter.incrementAndGet();
        LocalDateTime startTime = LocalDateTime.now();
        
        log.info("Check #{} started at {}", checkNumber, startTime.format(DATE_FORMATTER));
        
        try {
            List<NegativeStockRecordDTO> negativeStocks = fetchNegativeStockRecords();
            
            if (!negativeStocks.isEmpty()) {
                log.info("Check #{}: Found {} negative stock records", checkNumber, negativeStocks.size());
                emailNotificationService.sendNegativeStockAlert(negativeStocks);
                log.info("Check #{}: Alert email sent successfully", checkNumber);
            } else {
                log.info("Check #{}: No negative stock found", checkNumber);
            }
            
            long duration = java.time.Duration.between(startTime, LocalDateTime.now()).toMillis();
            log.info("Check #{} completed in {} ms", checkNumber, duration);
            
        } catch (Exception e) {
            String errorMsg = String.format("Check #%d failed: %s", checkNumber, e.getMessage());
            log.error(errorMsg, e);
            emailNotificationService.sendErrorAlert(errorMsg, e);
        }
    }
    
    /**
     * Manual trigger
     */
    public void triggerManualCheck() {
        log.info("Manual negative stock check triggered");
        checkNegativeStockEvery5Minutes();
    }
    
    /**
     * Fetch records from database
     */
    private List<NegativeStockRecordDTO> fetchNegativeStockRecords() throws SQLException {
        List<NegativeStockRecordDTO> records = new ArrayList<>();
        
        try (Connection connection = dataSource.getConnection();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(NEGATIVE_STOCK_QUERY)) {
            
            while (rs.next()) {
                NegativeStockRecordDTO record = new NegativeStockRecordDTO();
                
                // Use correct setter names matching DTO fields
                record.setApp(rs.getString("app"));
                record.setBranchcode(rs.getString("branchcode"));  // lowercase 'c'
                record.setClient(rs.getString("client"));
                record.setPartno(rs.getString("partno"));          // lowercase 'no'
                record.setPartdesc(rs.getString("partdesc"));      // lowercase 'desc'
                record.setBatchno(rs.getString("batchno"));        // lowercase 'no'
                record.setPallet(rs.getString("pallet"));
                record.setSku(rs.getString("sku"));
                record.setGrnno(rs.getString("grnno"));           // lowercase 'no'
                record.setGrndate(rs.getDate("grndate"));
                record.setStatus(rs.getString("status"));
                record.setExpdate(rs.getDate("expdate"));
                record.setSloc(rs.getString("sloc"));
                
                BigDecimal sqty = rs.getBigDecimal("sqty");
                record.setSqty(sqty != null ? sqty.intValue() : 0);
                
                records.add(record);
            }
        } catch (SQLException e) {
            log.error("Database error while fetching negative stock: {}", e.getMessage());
            throw e;
        }
        
        return records;
    }
    
    /**
     * Get monitoring statistics
     */
    public String getMonitoringStats() {
        return String.format("Negative Stock Monitoring Stats:\r\n"
        		+ "            -------------------------------\r\n"
        		+ "            Total checks performed: %d\r\n"
        		+ "            Last check: %s\r\n"
        		+ "            Status: %s\r\n"
        		+ "            Email alerts: %s\r\n"
        		+ "            Next check: Every 5 minutes",
            checkCounter.get(),
            LocalDateTime.now().format(DATE_FORMATTER),
            emailProperties.isEnabled() ? "ACTIVE" : "DISABLED",
            emailProperties.isEnabled() ? "ENABLED" : "DISABLED"
        );
    }
    
    /**
     * Test email service
     */
    public void sendTestEmail(String toEmail) throws Exception {
        if (!emailProperties.isEnabled()) {
            throw new Exception("Email service is disabled");
        }
        emailNotificationService.sendTestEmail(toEmail);
    }
}