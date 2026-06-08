package com.uniworld.wms.entity;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.uniworld.wms.dto.CreatedUpdatedDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mwms_pickrequesthdr")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MWMSPickRequesthdrVO {
	
	

	@Id
	@Column(name = "wt_pickrequesthdrid")
	private Long id;
	@Column(name = "buyerrefno",length =25)
	private String buyerRefNo;
	@Column(name = "buyerrefdate")
	private LocalDate buyerRefDate;
	@Column(name = "buyerorderno",length =25)
	private String buyerOrderNo;
	@Column(name = "buyerorderdate")
	private LocalDate buyerOrderDate;
	@Column(name = "buyersreference",length =25)
	private String buyersReference;
	@Column(name = "invoiceno",length =25)
	private String invoiceNo;
	@Column(name = "clientshortname",length =150)
	private String clientShortName;
	@Column(name = "clientname",length =250)
	private String clientName;
	@Column(name = "clientaddress",length =250)
	private String clientAddress;
	@Column(name = "customershortname",length =250)
	private String customerShortName;
	@Column(name = "customername",length =250)
	private String customerName;
	@Column(name = "customeraddress",length =350)
	private String customerAddress;
	@Column(name = "pickorder",length =25)
	private String pickOrder;
	@Column(name = "outtime",length =25)
	private String outTime;
	@Column(name = "docid",unique = true,length =25)
	private String docId;
	@Column(name = "docdate")
	private LocalDate docDate;
	@Column(name = "customer",length =250)
	private String customer;
	@Column(name = "client",length =150)
	private String client;
	@Column(name = "finyear",length =10)
	private String finYear;
	@Column(name = "branch",length =25)
	private String branch;
	@Column(name = "branchcode",length =25)
	private String branchCode;
	@Column(name = "createdby",length =25)
	private String createdBy;
	@Column(name = "modifiedby",length =25)
	private String updatedBy;
	@Column(name = "active")
	private String active;
	@Column(name = "cancel")
	private String cancel;
	@Column(name = "cancelremarks",length=150)
	private String cancelRemarks;
	
	@Column(name = "idocno",length=150)
	private String idocno;


	@Column(name = "sapodnqty",length=150)
	private String sapodnqty;
	@Column(name = "wmsorderqty",length=150)
	private String wmsorderqty;
	@Column(name = "discrepancyqty",length=150)
	private String discrepancyqty;

	

//	summary table
//	@Column(name = "totpqty")
//	private int totalPickQty=0;
//	@Column(name = "totqty")
//	private int totalOrderQty=0;
	
	@JsonManagedReference
	@OneToMany(cascade = CascadeType.ALL, mappedBy = "wmsPickRequestVO")
	private List<MWMSPickrequestdtlVO> wmsPickrequestdtlVO;

//	@JsonManagedReference
//	@OneToMany(cascade = CascadeType.ALL, mappedBy = "wmspickRequestVO")
//	private List<WMSPickrequestdtlVO> wmsPickrequestdtlVO;

	@Embedded
	private CreatedUpdatedDate commonDate = new CreatedUpdatedDate();

	public Object getMwmsPickrequestdtlList() {
		// TODO Auto-generated method stub
		return null;
	}
}