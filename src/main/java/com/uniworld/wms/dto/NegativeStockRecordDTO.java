package com.uniworld.wms.dto;

import lombok.Data;
import java.util.Date;

@Data
public class NegativeStockRecordDTO {
    private String app;           // WMS or MWMS
    private String branchcode;    // MUMW or DELW
    private String client;        // Client name
    private String partno;        // Part number
    private String partdesc;      // Part description
    private String batchno;       // Batch number
    private String pallet;        // Pallet
    private String sku;           // SKU
    private String grnno;         // GRN number
    private Date grndate;         // GRN date
    private String status;        // Status
    private Date expdate;         // Expiry date
    private String sloc;          // Storage location
    private Integer sqty;         // Summed quantity (negative)
}