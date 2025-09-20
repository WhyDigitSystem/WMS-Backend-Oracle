package com.uniworld.wms.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.uniworld.wms.dto.WMSPickrequestDTO;
import com.uniworld.wms.entity.WMSPickRequestVO;
import com.uniworld.wms.exception.ApplicationException;

@Service

public interface WMSPickRequestService {

//    List<WMSPickRequestVO> getAllPickRequest(String finYear, String branchCode, String client) throws ApplicationException;
    
//    WMSPickRequestVO getPickRequestById(Long id) throws ApplicationException;
    
    Map<String, Object> createUpdatePickRequest(WMSPickrequestDTO pickRequestDTO) throws ApplicationException;

	WMSPickRequestVO getPickRequestById(long id);

	List<WMSPickRequestVO> findAllPickRequest(String finYear, String branchCode, String client);

	Map<String, Object> createUpdatePickRequestNew(Long pickRequestHdrId, List<Long> pickRequestDtlId);
    
    

	
}