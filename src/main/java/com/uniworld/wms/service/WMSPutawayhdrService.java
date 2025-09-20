package com.uniworld.wms.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.uniworld.wms.dto.WMSPutawayhdrDTO;
import com.uniworld.wms.entity.WMSPutawayhdrVO;
import com.uniworld.wms.exception.ApplicationException;

@Service
public interface WMSPutawayhdrService {

//	Map<String, Object> createUpdatePutawayNew(Long putawayHdrId, List<Long> putawayDtlId);

	List<WMSPutawayhdrVO> findAllPutawayHdr(String finYr, String branchCode, String client);

	WMSPutawayhdrVO getPutawayHdrById(long id);

	Map<String, Object> createUpdatePutawayHdr(WMSPutawayhdrDTO putawayhdrDTO) throws ApplicationException;

//	Map<String, Object> updatePutawayQcStatus(Long putawayHdrId, List<Long> putawayDtlIds);

//	Map<String, Object> createUpdatePutaway(WMSPutawayhdrDTO putawayDTO) throws ApplicationException;

}
