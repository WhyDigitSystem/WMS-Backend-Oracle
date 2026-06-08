package com.uniworld.wms.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Component
@ConfigurationProperties(prefix = "email.alert")
@Data
public class EmailAlertProperties {
    private String from = "gjayabalan08@gmail.com";
    private String[] to = {"jayabalan.guru@uniworld-logistics.com"};
    private String[] cc = {};
    private String[] bcc = {};
    private String subjectPrefix = "[WMS Alert]";
    
    // Enable/disable feature
    private boolean enabled = true;
    
    // Alert thresholds
    private int alertThreshold = 0; // Alert when negative stock found
    
    // Notification settings
    private boolean sendHtmlEmail = true;
    private boolean includeDetailsInEmail = true;
}