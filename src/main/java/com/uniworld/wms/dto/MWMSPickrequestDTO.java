package com.uniworld.wms.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MWMSPickrequestDTO {

	
	private Long id;
	private String buyerRefNo;
	private LocalDate buyerRefDate;
	private String buyerOrderNo;
	private LocalDate buyerOrderDate;
	private String buyersReference;
	private String invoiceNo;
	private String clientShortName;
	private String clientName;
	private String clientAddress;
	private String customerShortName;
	private String customerName;
	private String customerAddress;
	private String pickOrder;
	private String outTime;
	private String customer;
	private String client;
	private String finYear;
	private String branch;
	private String branchCode;
	private String createdBy;
	private String docid;
	private String docdate;
	private String idocno;
	private String sapodnqty;
	private String wmsorderqty;
	private String discrepancyqty;
	
	List<MWMSPickrequestdtlDTO> pickRequestDtlDTO;
}





