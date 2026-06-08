package com.uniworld.wms.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MWMSPutawaydtlDTO {

    private Long id;
    private Long wtGrnAmendmentHdrId;
    private String lrHawbHblNo;
    private String indcNo;
    private String itemType;
    private String partNo;
    private String partDesc;
    private Double weight;
    private String remarks;
    private String locationType;
    private String rowNo;
    private String bay;
    private String levelNo;
    private String palletNo;
    private Double rate;
    private Double amount;
    private Double pRate;
    private Double pAmount;
    private Long wtPutawaydtlRow;
    private Long wtPutawayhdrId;
    private Long sQty;
    private Long ssQty;
    private String sku;
    private String sSku;
    private Long invQty;
    private Long recQty;
    private Long shortQty;
    private Long damageQty;
    private Long sssQty;
    private String qcFlag;
    private Long noOfPallet;
    private Long suQty;
    private Long rpQty;
    private Long srpQty;
    private Long palletCount;
    private Long palletQty;
    private String defectiveQcFlag;
    private Long bkPalletQty;
    private Long grnQty;
    private String plFlag;
    private String hqcFlag;
    private String pGroup;
    private String batchNo;
    private LocalDate batchDt;
    private String tPartNo;
    private LocalDate expDate;
    private String qrPartNo;
    private String verified;
    private String qrPallet;
    private String qrpPartNo;
    private String dStatus;
    private String vFlg;
    private String batchStatus;
    private String sloc;
}