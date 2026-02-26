package com.uniworld.wms.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MWMSPutawayhdrDTO {

    private Long id;
    private String cancel;
    private Long sourceId;
    private String mapName;
    private String userName;
    private LocalDateTime modifiedOn;
    private String createdBy;
    private LocalDateTime createdOn;
    private Long wkId;
    private String appLevel;
    private String appDesc;
    private String appSLevel;
    private String cancelRemarks;
    private String wfRoles;
    private Long recId;
    private String approval;
    private String finYr;
    private String branch;
    private String branchCode;
    private Long branchId;
    private String docTypeCode;
    private String prefix;
    private String docId;
    private LocalDate docDate;
    private String entryNo;
    private LocalDate entryDate;
    private String shortName;
    private String supplier;
    private String supplierType;
    private String carrier;
    private String modeOfShipment;
    private String vehicleType;
    private String vehicleNo;
    private String driverName;
    private String contact;
    private String goodsDesc;
    private LocalDateTime inTime;
    private LocalDateTime outTime;
    private String securityPersonName;
    private LocalDate grnDate;
    private String grnFlag;
    private String type;
    private Long transId;
    private String sourceScreen;
    private String subTypeCode;
    private String customer;
    private String client;
    private String warehouse;
    private String refNo;
    private LocalDate refDate;
    private String core;
    private String clientType;
    private String paRule;
    private String lType;
    private String rowControl;
    private String levelControl;
    private String palletPick;
    private String locationClass;
    private LocalDate stockDate;
    private String grnNo;
    private Long totGrnQty;
    private Long totPutawayQty;
    private String wStatus;
    private String statusCtrl;
    private Long sTransId;
    private String fifoFlag;
    private LocalDate finYrEndt;
    private Long totRecQty;
    private String lotNo;
    private String pFlag;
    private String enteredBy;
    private String dataLoad;
    private String idocno;
    
    private List<MWMSPutawaydtlDTO> putawayDtlDTOs;
}