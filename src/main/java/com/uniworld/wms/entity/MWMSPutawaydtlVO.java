package com.uniworld.wms.entity;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonBackReference;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mwms_putawaydtl")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MWMSPutawaydtlVO {

    @Id
    @Column(name = "wt_putawaydtlid")
    private Long id;
    
    @Column(name = "wt_grnamendmenthdrid")
    private Long wtGrnAmendmentHdrId;
    
    @Column(name = "lrhawbhblno", length = 100)
    private String lrHawbHblNo;
    
    @Column(name = "indcno", length = 100)
    private String indcNo;
    
    @Column(name = "itemtype", length = 50)
    private String itemType;
    
    @Column(name = "partno", length = 100)
    private String partNo;
    
    @Column(name = "partdesc", length = 500)
    private String partDesc;
    
    @Column(name = "weight")
    private Double weight;
    
    @Column(name = "remarks", length = 500)
    private String remarks;
    
    @Column(name = "locationtype", length = 50)
    private String locationType;
    
    @Column(name = "rowno", length = 50)
    private String rowNo;
    
    @Column(name = "bay", length = 50)
    private String bay;
    
    @Column(name = "levelno", length = 50)
    private String levelNo;
    
    @Column(name = "palletno", length = 100)
    private String palletNo;
    
    @Column(name = "rate")
    private Double rate;
    
    @Column(name = "amount")
    private Double amount;
    
    @Column(name = "prate")
    private Double pRate;
    
    @Column(name = "pamount")
    private Double pAmount;
    
    @Column(name = "wt_putawaydtlrow")
    private Long wtPutawaydtlRow;
    
    @Column(name = "wt_putawayhdrid")
    private Long wtPutawayhdrId; 
    
    @Column(name = "sqty")
    private Long sQty;
    
    @Column(name = "ssqty")
    private Long ssQty;
    
    @Column(name = "sku", length = 100)
    private String sku;
    
    @Column(name = "ssku", length = 100)
    private String sSku;
    
    @Column(name = "invqty")
    private Long invQty;
    
    @Column(name = "recqty")
    private Long recQty;
    
    @Column(name = "shortqty")
    private Long shortQty;
    
    @Column(name = "damageqty")
    private Long damageQty;
    
    @Column(name = "sssqty")
    private Long sssQty;
    
    @Column(name = "qcflag", length = 1)
    private String qcFlag;
    
    @Column(name = "noofpallet")
    private Long noOfPallet;
    
    @Column(name = "suqty")
    private Long suQty;
    
    @Column(name = "rpqty")
    private Long rpQty;
    
    @Column(name = "srpqty")
    private Long srpQty;
    
    @Column(name = "palletcount")
    private Long palletCount;
    
    @Column(name = "palletqty")
    private Long palletQty;
    
    @Column(name = "defectiveqcflag", length = 1)
    private String defectiveQcFlag;
    
    @Column(name = "bk_palletqty")
    private Long bkPalletQty;
    
    @Column(name = "grnqty")
    private Long grnQty;
    
    @Column(name = "plflag", length = 1)
    private String plFlag;
    
    @Column(name = "hqcflag", length = 1)
    private String hqcFlag;
    
    @Column(name = "pgroup", length = 50)
    private String pGroup;
    
    @Column(name = "batchno", length = 100)
    private String batchNo;
    
    @Column(name = "batchdt")
    private LocalDate batchDt;
    
    @Column(name = "tpartno", length = 100)
    private String tPartNo;
    
    @Column(name = "expdate")
    private LocalDate expDate;
    
    @Column(name = "qrpartno", length = 100)
    private String qrPartNo;
    
    @Column(name = "verified", length = 1)
    private String verified;
    
    @Column(name = "qrpallet", length = 100)
    private String qrPallet;
    
    @Column(name = "qrppartno", length = 100)
    private String qrpPartNo;
    
    @Column(name = "dstatus", length = 50)
    private String dStatus;
    
    @Column(name = "vflg", length = 1)
    private String vFlg;
    
    @Column(name = "batchstatus", length = 30)
    private String batchStatus;
    
    @Column(name = "sloc", length = 10)
    private String sloc;

    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wt_putawayhdrid", insertable = false, updatable = false)
    private MWMSPutawayhdrVO wtPutawayhdr;
}