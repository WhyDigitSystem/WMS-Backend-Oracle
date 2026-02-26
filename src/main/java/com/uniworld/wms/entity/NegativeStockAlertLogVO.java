package com.uniworld.wms.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "wt_negativestocklog", 
       uniqueConstraints = @UniqueConstraint(columnNames = {
           "alert_date", "app", "branchcode", "client", "partno", "batchno", "pallet", "grnno","sqty"
       }))
@Data
public class NegativeStockAlertLogVO {
    
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "negativeloggen")
	@SequenceGenerator(name = "negativeloggen", sequenceName = "negativeloggenseq", initialValue = 1000000001, allocationSize = 1)
    private Long id;
    
    @Column(name = "alert_date", nullable = false)
    private LocalDate alertDate;
    
    @Column(name = "app", nullable = false, length = 10)
    private String app;
    
    @Column(name = "branchcode", nullable = false, length = 10)
    private String branchcode;
    
    @Column(name = "client", nullable = false, length = 100)
    private String client;
    
    @Column(name = "partno", nullable = false, length = 50)
    private String partno;
    
    @Column(name = "partdesc", length = 500)
    private String partdesc;
    
    @Column(name = "batchno", length = 100)
    private String batchno;
    
    @Column(name = "pallet", length = 50)
    private String pallet;
    
    @Column(name = "sku", length = 100)
    private String sku;
    
    @Column(name = "grnno", nullable = false, length = 50)
    private String grnno;
    
    @Column(name = "grndate")
    @Temporal(TemporalType.DATE)
    private Date grndate;
    
    @Column(name = "status", length = 50)
    private String status;
    
    @Column(name = "expdate")
    @Temporal(TemporalType.DATE)
    private Date expdate;
    
    @Column(name = "sloc", length = 50)
    private String sloc;
    
    @Column(name = "sqty")
    private Integer sqty;
    
    @Column(name = "alert_sent_flag", length = 1)
    private Character alertSentFlag = 'F';
    
    @Column(name = "email_sent_date")
    private LocalDateTime emailSentDate;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}