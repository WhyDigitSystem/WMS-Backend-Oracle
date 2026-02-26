
package com.uniworld.wms.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.uniworld.wms.dto.MWMSPutawayhdrDTO;
import com.uniworld.wms.entity.MWMSPutawayhdrVO;
import com.uniworld.wms.exception.ApplicationException;

@Service
public interface MWMSPutawayhdrService {

//	Map<String, Object> createUpdatePutawayNew(Long putawayHdrId, List<Long> putawayDtlId);

	List<MWMSPutawayhdrVO> findAllPutawayHdr(String finYr, String branchCode, String client);

	MWMSPutawayhdrVO getPutawayHdrById(long id);

	Map<String, Object> createUpdatePutawayHdr(MWMSPutawayhdrDTO putawayhdrDTO) throws ApplicationException;

//	Map<String, Object> updatePutawayQcStatus(Long putawayHdrId, List<Long> putawayDtlIds);

//	Map<String, Object> createUpdatePutaway(WMSPutawayhdrDTO putawayDTO) throws ApplicationException;

}
