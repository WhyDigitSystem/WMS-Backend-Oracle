package com.uniworld.wms.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.uniworld.wms.dto.MWMSPickrequestDTO;
import com.uniworld.wms.dto.WMSPickrequestDTO;
import com.uniworld.wms.entity.MWMSPickRequesthdrVO;
import com.uniworld.wms.entity.WMSPickRequestVO;
import com.uniworld.wms.exception.ApplicationException;

@Service
public interface MWMSPickRequestService {

	  Map<String, Object> createUpdatePickRequest(MWMSPickrequestDTO pickRequestDTO) throws ApplicationException;

		MWMSPickRequesthdrVO getPickRequestById(long id);

		List<MWMSPickRequesthdrVO> findAllPickRequest(String finYear, String branchCode, String client);

		Map<String, Object> createUpdatePickRequestNew(Long pickRequestHdrId, List<Long> pickRequestDtlId);
	    
}


