package com.uniworld.wms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.stereotype.Service;

import com.uniworld.wms.dto.MultiplePickDTO;
import com.uniworld.wms.dto.PickRequestDTO;
import com.uniworld.wms.entity.BuyerOrderVO;
import com.uniworld.wms.entity.PickRequestVO;
import com.uniworld.wms.exception.ApplicationException;

@Service
public interface PickRequestService {
    
    List<PickRequestVO> getAllPickRequest(Long orgId, String finYear, String branch, String branchCode, String client,
            String warehouse);

    PickRequestVO getPickRequestById(Long id);

    Map<String, Object> createUpdatePickRequest(@Valid PickRequestDTO pickRequestDTO) throws ApplicationException;
    
    String getPickRequestDocId(Long orgId, String finYear, String branch, String branchCode, String client);
    
    List<BuyerOrderVO> getBuyerRefNoFromBuyerOrderForPickRequest(Long orgId, String finYear, String branchCode,
            String warehouse, String client);
    
    List<Map<String,Object>> getFillGridDetailsForPickRequest(Long orgId, String branchCode, String client,
            String buyerOrderDocId, String pickRequestDocId, String pickStatus);

    
    //BO details for Multiple Pick request
    List<Map<String, Object>> getPendingBuyerOrderDetailsForPickRequest(Long orgId, String finYear, String branchCode,
            String warehouse, String client);
    
    Map<String, Object> createMultiplePickRequest(List<MultiplePickDTO> multiplePickDTOList) throws ApplicationException;

    List<Map<String, Object>> getPicrequestDashboard(Long orgId, String branchCode, String client, String month,
            String finyear);
    
    Map<String, Object> createUpdatePickRequestNew(Long pickRequestHdrId, List<Long> pickRequestDtlId);
}