package com.uniworld.wms.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor
public class MWMSPickrequestdtlDTO {
	private String partNo;
	private String partDesc;
	private String sku;
	private String core;
	private String bin;
	private String grnNo;
	private LocalDate grnDate;
	private String batchNo;
	private LocalDate batchDate;
	private int orderQty;
	private int availQty;
	private int sQty;
	private int remainQty;
	private String remarks;
	private String binClass;
	private String binType;
	private String cellType;
	private LocalDate expDate;
	private String qcFlag;
	private String sloc;
	private String batchqi;
}


