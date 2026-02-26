package com.uniworld.wms.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mwms_putawayhdr")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MWMSPutawayhdrVO {

    @Id
    @Column(name = "wt_putawayhdrid")
    private Long id;
    
    @Column(name = "cancel", length = 1)
    private String cancel;
    
    @Column(name = "sourceid")
    private Long sourceId;
    
    @Column(name = "mapname", length = 100)
    private String mapName;
    
    @Column(name = "username", length = 100)
    private String userName;
    
    @Column(name = "modifiedon")
    private LocalDateTime modifiedOn;
    
    @Column(name = "createdby", length = 100)
    private String createdBy;
    
    @Column(name = "createdon")
    private LocalDateTime createdOn;
    
    @Column(name = "wkid")
    private Long wkId;
    
    @Column(name = "app_level", length = 50)
    private String appLevel;
    
    @Column(name = "app_desc", length = 200)
    private String appDesc;
    
    @Column(name = "app_slevel", length = 50)
    private String appSLevel;
    
    @Column(name = "cancelremarks", length = 500)
    private String cancelRemarks;
    
    @Column(name = "wbroles", length = 200)
    private String wfRoles;
    
    @Column(name = "recid")
    private Long recId;
    
    @Column(name = "approval", length = 50)
    private String approval;
    
    @Column(name = "finyr", length = 10)
    private String finYr;
    
    @Column(name = "branch", length = 100)
    private String branch;
    
    @Column(name = "branchcode", length = 50)
    private String branchCode;
    
    @Column(name = "branchid")
    private Long branchId;
    
    @Column(name = "doctypecode", length = 50)
    private String docTypeCode;
    
    @Column(name = "prefix", length = 20)
    private String prefix;
    
    @Column(name = "docid", length = 100)
    private String docId;
    
    @Column(name = "docdate")
    private LocalDate docDate;
    
    @Column(name = "entryno", length = 100)
    private String entryNo;
    
    @Column(name = "entrydate")
    private LocalDate entryDate;
    
    @Column(name = "shortname", length = 100)
    private String shortName;
    
    @Column(name = "supplier", length = 200)
    private String supplier;
    
    @Column(name = "suppliertype", length = 50)
    private String supplierType;
    
    @Column(name = "carrier", length = 100)
    private String carrier;
    
    @Column(name = "modeofshipment", length = 50)
    private String modeOfShipment;
    
    @Column(name = "vehicletype", length = 50)
    private String vehicleType;
    
    @Column(name = "vehicleno", length = 50)
    private String vehicleNo;
    
    @Column(name = "drivername", length = 100)
    private String driverName;
    
    @Column(name = "contact", length = 50)
    private String contact;
    
    @Column(name = "goodsdesc", length = 500)
    private String goodsDesc;
    
    @Column(name = "intime")
    private LocalDateTime inTime;
    
    @Column(name = "outtime")
    private LocalDateTime outTime;
    
    @Column(name = "securitypersonname", length = 100)
    private String securityPersonName;
    
    @Column(name = "grndate")
    private LocalDate grnDate;
    
    @Column(name = "grnflag", length = 1)
    private String grnFlag;
    
    @Column(name = "type", length = 50)
    private String type;
    
    @Column(name = "transid")
    private Long transId;
    
    @Column(name = "sourcescreen", length = 100)
    private String sourceScreen;
    
    @Column(name = "subtypecode", length = 50)
    private String subTypeCode;
    
    @Column(name = "customer", length = 200)
    private String customer;
    
    @Column(name = "client", length = 200)
    private String client;
    
    @Column(name = "warehouse", length = 200)
    private String warehouse;
    
    @Column(name = "refno", length = 100)
    private String refNo;
    
    @Column(name = "refdate")
    private LocalDate refDate;
    
    @Column(name = "core", length = 50)
    private String core;
    
    @Column(name = "clienttype", length = 50)
    private String clientType;
    
    @Column(name = "parule", length = 50)
    private String paRule;
    
    @Column(name = "ltype", length = 50)
    private String lType;
    
    @Column(name = "rowcontrol", length = 50)
    private String rowControl;
    
    @Column(name = "levelcontrol", length = 50)
    private String levelControl;
    
    @Column(name = "palletpick", length = 50)
    private String palletPick;
    
    @Column(name = "locationclass", length = 50)
    private String locationClass;
    
    @Column(name = "stockdate")
    private LocalDate stockDate;
    
    @Column(name = "grnno", length = 100)
    private String grnNo;
    
    @Column(name = "totgrnqty")
    private Long totGrnQty;
    
    @Column(name = "totputawayqty")
    private Long totPutawayQty;
    
    @Column(name = "wstatus", length = 50)
    private String wStatus;
    
    @Column(name = "statusctrl", length = 50)
    private String statusCtrl;
    
    @Column(name = "stransid")
    private Long sTransId;
    
    @Column(name = "fifoflag", length = 1)
    private String fifoFlag;
    
    @Column(name = "finyrendt")
    private LocalDate finYrEndt;
    
    @Column(name = "totrecqty")
    private Long totRecQty;
    
    @Column(name = "lotno", length = 100)
    private String lotNo;
    
    @Column(name = "pflag", length = 1)
    private String pFlag;
    
    @Column(name = "enteredby", length = 100)
    private String enteredBy;
    
    @Column(name = "dataload", length = 1)
    private String dataLoad;
    
    @Column(name = "idocno", length = 50)
    private String idocno;

    @JsonManagedReference
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "wtPutawayhdr")
    private List<MWMSPutawaydtlVO> mwmsPutawaydtlList;
}