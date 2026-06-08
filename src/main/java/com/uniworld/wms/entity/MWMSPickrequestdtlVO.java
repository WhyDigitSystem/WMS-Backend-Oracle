package com.uniworld.wms.entity;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonBackReference;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mwms_pickrequestdtl")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MWMSPickrequestdtlVO {

	
	@Id
	@Column(name = "wt_pickrequestdtlid")
	private Long id;

	@Column(name = "partno",length =25)
	private String partNo;
	@Column(name = "partdesc",length =150)
	private String partDesc;
	@Column(name = "sku",length =25)
	private String sku;
	@Column(name = "core",length =25)
	private String core;
	@Column(name = "bin",length =25)
	private String bin;
	@Column(name = "grnno",length =25)
	private String grnNo;
	@Column(name = "grndate")
	private LocalDate grnDate;
	@Column(name = "batchno",length =25)
	private String batchNo;
	@Column(name = "batchdate")
	private LocalDate batchDate;
	@Column(name = "orderqty")
	private int orderQty;
	@Column(name = "avlqty")
	private int availQty;
	@Column(name = "sQty")
	private int sqty;
	
	@Column(name = "remaingqty")
	private int remainQty;
	
	
	@Column(name = "ssku",length =25)
	private String ssku;
	@Column(name = "expdate")
	private LocalDate expDate;
	@Column(name = "qcflag",length =25)
	private String qcFlag;
	
	@Column(name = "sloc",length =10)
	private String sloc;
	
	@Column(name = "batchqi",length =30)
	private String batchqi;
	
	@JsonBackReference
	@ManyToOne
	@JoinColumn(name = "wt_pickrequesthdrid")
	private MWMSPickRequesthdrVO wmsPickRequestVO;
	
//	@JsonBackReference
//	@ManyToOne
//	@JoinColumn(name = "wt_pickrequesthdrid")
//	private WMSPickRequestVO wmspickRequestVO;

}