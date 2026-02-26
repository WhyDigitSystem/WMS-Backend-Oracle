package com.uniworld.wms.service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uniworld.wms.config.EmailAlertProperties;
import com.uniworld.wms.dto.NegativeStockRecordDTO;
import com.uniworld.wms.entity.NegativeStockAlertLogVO;
import com.uniworld.wms.repo.NegativeStockAlertLogRepo;

import lombok.extern.slf4j.Slf4j;

@Service
@Primary
@Slf4j
public class EmailAlertService implements EmailNotificationService {
    
    @Value("${spring.mail.username}")
    private String username;
    
    @Value("${spring.mail.password}")
    private String password;
    
    @Value("${app.email.recipients}")
    private String[] recipients;
    
    @Autowired
    private EmailAlertProperties emailProperties;
    
    @Autowired
    private NegativeStockAlertLogRepo alertLogRepository;
    
    @Override
    @Transactional
    public void sendNegativeStockAlert(List<NegativeStockRecordDTO> records) {
        log.info("=== STARTING EMAIL ALERT ===");
        
        if (records == null || records.isEmpty()) {
            log.info("No negative stock records to process");
            return;
        }
        
        if (recipients == null || recipients.length == 0) {
            log.error("❌ No recipients configured");
            return;
        }
        
        log.info("📧 Sending to: {}", String.join(", ", recipients));
        log.info("📊 Total incoming records: {}", records.size());
        
        // Get today's date
        LocalDate today = LocalDate.now();
        
        // Filter records that haven't been alerted today
        List<NegativeStockRecordDTO> recordsToAlert = new ArrayList<>();
        List<NegativeStockAlertLogVO> logsToUpdate = new ArrayList<>();
        
        for (NegativeStockRecordDTO record : records) {
            // Check if alert was already sent today for this item
            Optional<NegativeStockAlertLogVO> existingLog = alertLogRepository.findByUniqueKey(
                    today,
                    safeString(record.getApp()),
                    safeString(record.getBranchcode()),
                    safeString(record.getClient()),
                    safeString(record.getPartno()),
                    safeString(record.getBatchno()),
                    safeString(record.getGrnno()),
                    safeString(record.getPallet())
            );
            
            if (existingLog.isPresent()) {
                NegativeStockAlertLogVO logEntry = existingLog.get();
                if (logEntry.getAlertSentFlag() != null && logEntry.getAlertSentFlag() == 'T') {
                    // Already alerted today, skip
                    log.debug("Skipping already alerted item: {} - {} - {}", 
                            record.getPartno(), record.getGrnno(), record.getClient());
                    continue;
                } else {
                    // Entry exists but alert not sent yet, update it
                    logEntry.setAlertSentFlag('T');
                    logEntry.setEmailSentDate(LocalDateTime.now());
                    // Update all fields
                    updateLogEntry(logEntry, record);
                    logsToUpdate.add(logEntry);
                }
            } else {
                // Create new log entry with ALL columns
                NegativeStockAlertLogVO newLog = createNewLogEntry(today, record);
                logsToUpdate.add(newLog);
            }
            
            recordsToAlert.add(record);
        }
        
        // Save all log entries
        if (!logsToUpdate.isEmpty()) {
            alertLogRepository.saveAll(logsToUpdate);
            log.info("Updated {} alert log entries", logsToUpdate.size());
        }
        
        if (recordsToAlert.isEmpty()) {
            log.info("No new negative stock items to alert today");
            return;
        }
        
        log.info("📨 New records requiring alert: {}", recordsToAlert.size());
        
        try {
            sendEmail(recordsToAlert);
        } catch (Exception e) {
            log.error("❌ EMAIL FAILED: {}", e.getMessage(), e);
            // Rollback the flag if email fails
            rollbackAlertFlags(logsToUpdate);
            throw new RuntimeException("Failed to send email", e);
        }
    }
    
    private NegativeStockAlertLogVO createNewLogEntry(LocalDate today, NegativeStockRecordDTO record) {
        NegativeStockAlertLogVO newLog = new NegativeStockAlertLogVO();
        newLog.setAlertDate(today);
        newLog.setApp(safeString(record.getApp()));
        newLog.setBranchcode(safeString(record.getBranchcode()));
        newLog.setClient(safeString(record.getClient()));
        newLog.setPartno(safeString(record.getPartno()));
        newLog.setPartdesc(record.getPartdesc());
        newLog.setBatchno(record.getBatchno());
        newLog.setPallet(record.getPallet());
        newLog.setSku(record.getSku());
        newLog.setGrnno(safeString(record.getGrnno()));
        newLog.setGrndate(record.getGrndate());
        newLog.setStatus(record.getStatus());
        newLog.setExpdate(record.getExpdate());
        newLog.setSloc(record.getSloc());
        newLog.setSqty(record.getSqty());
        newLog.setAlertSentFlag('T');
        newLog.setEmailSentDate(LocalDateTime.now());
        return newLog;
    }
    
    private void updateLogEntry(NegativeStockAlertLogVO logEntry, NegativeStockRecordDTO record) {
        logEntry.setPartdesc(record.getPartdesc());
        logEntry.setBatchno(record.getBatchno());
        logEntry.setPallet(record.getPallet());
        logEntry.setSku(record.getSku());
        logEntry.setGrndate(record.getGrndate());
        logEntry.setStatus(record.getStatus());
        logEntry.setExpdate(record.getExpdate());
        logEntry.setSloc(record.getSloc());
        logEntry.setSqty(record.getSqty());
    }
    
    private String safeString(String input) {
        return input != null ? input : "";
    }
    
    private void sendEmail(List<NegativeStockRecordDTO> records) throws Exception {
        // Set up SMTP properties
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");
        props.put("mail.smtp.writetimeout", "5000");
        props.put("mail.debug", "true");
        
        // Create session with authentication
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
        
        // Create message
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(emailProperties.getFrom(), "WMS Alert System"));
        
        // Add all recipients
        for (String recipient : recipients) {
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(recipient));
        }
        
        message.setSubject("ALERT: Negative Stock Detected - " + records.size() + " Items");
        
        // Create multipart message for HTML content
        Multipart multipart = new MimeMultipart("alternative");
        
        // Create HTML part
        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(generateEmailContent(records), "text/html; charset=utf-8");
        multipart.addBodyPart(htmlPart);
        
        // Create plain text fallback
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(generatePlainTextContent(records), "utf-8");
        multipart.addBodyPart(textPart);
        
        message.setContent(multipart);
        
        log.info("📤 Sending email via direct SMTP...");
        Transport.send(message);
        log.info("✅ EMAIL SENT SUCCESSFULLY!");
    }
    
    private void rollbackAlertFlags(List<NegativeStockAlertLogVO> logs) {
        try {
            logs.forEach(log -> log.setAlertSentFlag('F'));
            alertLogRepository.saveAll(logs);
            log.info("Rolled back alert flags for {} items", logs.size());
        } catch (Exception e) {
            log.error("Failed to rollback alert flags", e);
        }
    }
    
    private String generateEmailContent(List<NegativeStockRecordDTO> records) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
        String currentTime = sdf.format(new Date());
        
        // Group records by application and branch
        Map<String, Map<String, List<NegativeStockRecordDTO>>> groupedRecords = new HashMap<>();
        for (NegativeStockRecordDTO record : records) {
            String app = record.getApp() != null ? record.getApp() : "Unknown";
            String branch = record.getBranchcode() != null ? record.getBranchcode() : "Unknown";
            
            groupedRecords
                .computeIfAbsent(app, k -> new HashMap<>())
                .computeIfAbsent(branch, k -> new ArrayList<>())
                .add(record);
        }
        
        StringBuilder html = new StringBuilder();
        
        // Use inline CSS and fallback fonts for better email client compatibility
        html.append("<!DOCTYPE html>")
            .append("<html lang='en'>")
            .append("<head>")
            .append("<meta charset='UTF-8'>")
            .append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>")
            .append("<title>Negative Stock Alert</title>")
            .append("<style>")
            .append("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f5f5f5; }")
            .append(".email-container { max-width: 1000px; margin: auto; background: white; border-radius: 5px; border: 1px solid #ddd; }")
            
            // Header
            .append(".header { background: #dc3545; color: white; padding: 20px; border-radius: 5px 5px 0 0; }")
            .append(".header h1 { margin: 0; font-size: 22px; font-weight: bold; }")
            .append(".alert-icon { color: #ffc107; margin-right: 10px; font-size: 24px; display: inline-block; }")
            
            // Message section
            .append(".message { padding: 20px; background: #fff3cd; border-left: 4px solid #ffc107; margin: 15px; border-radius: 4px; }")
            .append(".message p { margin: 0 0 10px 0; color: #856404; font-size: 14px; line-height: 1.5; }")
            
            // Summary section
            .append(".summary-section { padding: 0 20px; }")
            .append(".section-title { font-size: 16px; font-weight: bold; color: #333; margin: 20px 0 10px 0; padding-bottom: 5px; border-bottom: 2px solid #dc3545; }")
            
            // Summary table
            .append(".summary-table { width: 100%; border-collapse: collapse; margin-bottom: 20px; background: white; border: 1px solid #ddd; }")
            .append(".summary-table th { background: #343a40; color: white; padding: 12px; text-align: left; font-weight: bold; font-size: 13px; }")
            .append(".summary-table td { padding: 10px; border: 1px solid #dee2e6; font-size: 13px; }")
            .append(".summary-table tr:nth-child(even) { background-color: #f8f9fa; }")
            .append(".app-label { background: #007bff; color: white; padding: 3px 8px; border-radius: 3px; font-size: 11px; font-weight: bold; }")
            .append(".count-badge { background: #dc3545; color: white; padding: 3px 8px; border-radius: 3px; font-size: 11px; font-weight: bold; }")
            
            // Detail section
            .append(".detail-section { padding: 0 20px 20px 20px; }")
            .append(".detail-table { width: 100%; border-collapse: collapse; font-size: 12px; background: white; border: 1px solid #ddd; }")
            .append(".detail-table th { background: #495057; color: white; padding: 10px 8px; text-align: left; font-weight: bold; border: 1px solid #dee2e6; }")
            .append(".detail-table td { padding: 8px; border: 1px solid #dee2e6; }")
            .append(".serial-no { text-align: center; font-weight: bold; color: #6c757d; }")
            .append(".negative-qty { color: #dc3545; font-weight: bold; text-align: center; }")
            .append(".system-wms { background-color: #e7f1ff; }")
            .append(".system-mwms { background-color: #fff3cd; }")
            
            // Footer
            .append(".footer { background: #f8f9fa; padding: 15px 20px; border-top: 1px solid #dee2e6; }")
            .append(".action-required { background: #f8d7da; color: #721c24; padding: 10px; border-radius: 4px; border-left: 4px solid #dc3545; margin-bottom: 10px; font-size: 13px; }")
            .append(".timestamp { color: #6c757d; font-size: 11px; text-align: center; margin-top: 10px; }")
            .append("</style>")
            .append("</head>")
            .append("<body>")
            .append("<div class='email-container'>")
            
            // Header
            .append("<div class='header'>")
            .append("<h1><span class='alert-icon'>&#9888;</span> NEGATIVE STOCK ALERT</h1>")
            .append("</div>")
            
            // Message
            .append("<div class='message'>")
            .append("<p><strong>Dear Team,</strong></p>")
            .append("<p>Negative stock has been identified in the system. This may cause mismatch between system and physical inventory. Immediate investigation is required.</p>")
            .append("</div>")
            
            // Quick Summary Section
            .append("<div class='summary-section'>")
            .append("<div class='section-title'>QUICK SUMMARY (BRANCH-WISE)</div>");
        
        if (records.isEmpty()) {
            html.append("<p>No negative stock records found.</p>");
        } else {
            html.append("<table class='summary-table'>")
                .append("<thead>")
                .append("<tr>")
                .append("<th>Application</th>")
                .append("<th>Branch</th>")
                .append("<th>Clients Affected</th>")
                .append("<th>Negative Records</th>")
                .append("</tr>")
                .append("</thead>")
                .append("<tbody>");
            
            // Prepare summary data
            List<SummaryRow> summaryRows = new ArrayList<>();
            
            for (Map.Entry<String, Map<String, List<NegativeStockRecordDTO>>> appEntry : groupedRecords.entrySet()) {
                String app = appEntry.getKey();
                Map<String, List<NegativeStockRecordDTO>> branches = appEntry.getValue();
                
                for (Map.Entry<String, List<NegativeStockRecordDTO>> branchEntry : branches.entrySet()) {
                    String branch = branchEntry.getKey();
                    List<NegativeStockRecordDTO> branchRecords = branchEntry.getValue();
                    
                    // Count unique clients in this branch
                    long clientCount = branchRecords.stream()
                        .map(NegativeStockRecordDTO::getClient)
                        .filter(Objects::nonNull)
                        .distinct()
                        .count();
                    
                    summaryRows.add(new SummaryRow(app, branch, clientCount, branchRecords.size()));
                }
            }
            
            // Sort summary rows by application and record count
            summaryRows.sort((a, b) -> {
                int appCompare = a.app.compareTo(b.app);
                if (appCompare != 0) return appCompare;
                return Integer.compare(b.recordCount, a.recordCount);
            });
            
            // Add summary rows to table
            for (SummaryRow row : summaryRows) {
                html.append("<tr>")
                    .append("<td><strong>").append(escapeHtml(row.app)).append("</span></td>")
                    .append("<td><strong>").append(escapeHtml(row.branch)).append("</strong></td>")
                    .append("<td>").append(row.clientCount).append("</td>")
                    .append("<td><strong>").append(row.recordCount).append("</span></td>")
                    .append("</tr>");
            }
            
            html.append("</tbody>")
                .append("</table>");
        }
        html.append("</div>");
        
        // Detailed Sections by Application
        for (Map.Entry<String, Map<String, List<NegativeStockRecordDTO>>> appEntry : groupedRecords.entrySet()) {
            String app = appEntry.getKey();
            Map<String, List<NegativeStockRecordDTO>> branches = appEntry.getValue();
            
            // Sort branches alphabetically
            List<String> sortedBranches = new ArrayList<>(branches.keySet());
            Collections.sort(sortedBranches);
            
            for (String branch : sortedBranches) {
                List<NegativeStockRecordDTO> branchRecords = branches.get(branch);
                
                html.append("<div class='detail-section'>")
                    .append("<div class='section-title'>DETAILED NEGATIVE STOCK - ").append(escapeHtml(app)).append(" / ").append(escapeHtml(branch)).append("</div>")
                    .append("<table class='detail-table'>")
                    .append("<thead>")
                    .append("<tr>")
                    .append("<th>S.No</th>")
                    .append("<th>Application</th>")
                    .append("<th>Branch</th>")
                    .append("<th>Client</th>")
                    .append("<th>Part No</th>")
                    .append("<th>Part Desc</th>")
                    .append("<th>Batch</th>")
                    .append("<th>Pallet</th>")
                    .append("<th>SKU</th>")
                    .append("<th>GRN No</th>")
                    .append("<th>GRN Date</th>")
                    .append("<th>Status</th>")
                    .append("<th>Exp Date</th>")
                    .append("<th>Qty</th>")
                    .append("</tr>")
                    .append("</thead>")
                    .append("<tbody>");
                
                int serialNo = 1;
                for (NegativeStockRecordDTO record : branchRecords) {
                    String systemClass = "WMS".equalsIgnoreCase(app) ? "system-wms" : "system-mwms";
                    
                    html.append("<tr class='").append(systemClass).append("'>")
                        .append("<td class='serial-no'>").append(serialNo++).append("</td>")
                        .append("<td>").append(escapeHtml(app)).append("</td>")
                        .append("<td>").append(escapeHtml(branch)).append("</td>")
                        .append("<td>").append(escapeHtml(record.getClient())).append("</td>")
                        .append("<td><code>").append(escapeHtml(record.getPartno())).append("</code></td>")
                        .append("<td>").append(escapeHtml(truncateText(record.getPartdesc(), 20))).append("</td>")
                        .append("<td>").append(escapeHtml(record.getBatchno() != null ? record.getBatchno() : "-")).append("</td>")
                        .append("<td>").append(escapeHtml(record.getPallet() != null ? record.getPallet() : "-")).append("</td>")
                        .append("<td>").append(escapeHtml(record.getSku() != null ? record.getSku() : "PCS")).append("</td>")
                        .append("<td>").append(escapeHtml(record.getGrnno() != null ? record.getGrnno() : "N/A")).append("</td>")
                        .append("<td>").append(formatDate(record.getGrndate())).append("</td>")
                        .append("<td>").append(escapeHtml(record.getStatus() != null ? record.getStatus() : "R")).append("</td>")
                        .append("<td>").append(formatDate(record.getExpdate())).append("</td>")
                        .append("<td class='negative-qty'>").append(record.getSqty() != null ? record.getSqty() : 0).append("</td>")
                        .append("</tr>");
                }
                
                html.append("</tbody>")
                    .append("</table>")
                    .append("</div>");
            }
        }
        
        // Footer
        html.append("<div class='footer'>")
            .append("<div class='action-required'>")
            .append("<strong>ACTION REQUIRED:</strong> Please investigate and resolve immediately.")
            .append("</div>")
            .append("<div class='timestamp'>")
            .append("Alert generated: ").append(currentTime).append(" | WMS Monitoring System")
            .append("</div>")
            .append("</div>")
            .append("</div>")
            .append("</body>")
            .append("</html>");
        
        return html.toString();
    }
    
    private String generatePlainTextContent(List<NegativeStockRecordDTO> records) {
        StringBuilder text = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
        
        text.append("NEGATIVE STOCK ALERT\n")
            .append("====================\n\n")
            .append("Dear Team,\n\n")
            .append("Negative stock has been identified in the system. This may cause mismatch between system and physical inventory.\n")
            .append("Immediate investigation is required.\n\n")
            .append("Total Records: ").append(records.size()).append("\n\n");
        
        // Group records
        Map<String, Map<String, List<NegativeStockRecordDTO>>> groupedRecords = new HashMap<>();
        for (NegativeStockRecordDTO record : records) {
            String app = record.getApp() != null ? record.getApp() : "Unknown";
            String branch = record.getBranchcode() != null ? record.getBranchcode() : "Unknown";
            
            groupedRecords
                .computeIfAbsent(app, k -> new HashMap<>())
                .computeIfAbsent(branch, k -> new ArrayList<>())
                .add(record);
        }
        
        // Summary
        text.append("SUMMARY:\n");
        for (Map.Entry<String, Map<String, List<NegativeStockRecordDTO>>> appEntry : groupedRecords.entrySet()) {
            String app = appEntry.getKey();
            for (Map.Entry<String, List<NegativeStockRecordDTO>> branchEntry : appEntry.getValue().entrySet()) {
                String branch = branchEntry.getKey();
                List<NegativeStockRecordDTO> branchRecords = branchEntry.getValue();
                long clientCount = branchRecords.stream()
                    .map(NegativeStockRecordDTO::getClient)
                    .filter(Objects::nonNull)
                    .distinct()
                    .count();
                
                text.append("- ").append(app).append(" / ").append(branch)
                    .append(": ").append(branchRecords.size()).append(" records, ")
                    .append(clientCount).append(" clients affected\n");
            }
        }
        
        text.append("\nDETAILS:\n");
        int recordNo = 1;
        for (NegativeStockRecordDTO record : records) {
            text.append(recordNo++).append(". ")
                .append("App: ").append(record.getApp() != null ? record.getApp() : "Unknown").append(", ")
                .append("Branch: ").append(record.getBranchcode() != null ? record.getBranchcode() : "Unknown").append(", ")
                .append("Client: ").append(record.getClient() != null ? record.getClient() : "Unknown").append(", ")
                .append("Part: ").append(record.getPartno() != null ? record.getPartno() : "N/A").append(", ")
                .append("Qty: ").append(record.getSqty() != null ? record.getSqty() : 0).append("\n");
        }
        
        text.append("\nACTION REQUIRED: Please investigate and resolve immediately.\n\n")
            .append("Alert generated: ").append(sdf.format(new Date()))
            .append("\nWMS Monitoring System");
        
        return text.toString();
    }
    
    // Helper class for summary rows
    private static class SummaryRow {
        String app;
        String branch;
        long clientCount;
        int recordCount;
        
        SummaryRow(String app, String branch, long clientCount, int recordCount) {
            this.app = app;
            this.branch = branch;
            this.clientCount = clientCount;
            this.recordCount = recordCount;
        }
    }
    
    // Helper methods
    private String truncateText(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }
    
    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
    
    private String formatDate(Date date) {
        if (date == null) return "-";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(date);
    }
    
    @Override
    public void sendErrorAlert(String errorMessage, Exception exception) {
        log.error("Error alert: {} - {}", errorMessage, exception.getMessage());
    }
    
    @Override
    public void sendMonitoringStatus(String status) {
        log.info("Status: {}", status);
    }
    
    @Override
    public void sendTestEmail(String toEmail) {
        log.info("Test email would be sent to: {}", toEmail);
    }
}