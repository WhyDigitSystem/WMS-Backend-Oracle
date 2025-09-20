package com.uniworld.wms.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uniworld.wms.dto.WMSPickrequestDTO;
import com.uniworld.wms.dto.WMSPickrequestdtlDTO;
import com.uniworld.wms.entity.PickRequestVO;
import com.uniworld.wms.entity.WMSPickRequestVO;
import com.uniworld.wms.entity.WMSPickrequestdtlVO;
import com.uniworld.wms.exception.ApplicationException;
import com.uniworld.wms.repo.PickRequestRepo;
import com.uniworld.wms.repo.WMSPickRequestDtlRepo;
import com.uniworld.wms.repo.WMSPickRequestRepo;

@Service
public class WMSPickRequestServiceImpl implements WMSPickRequestService {

    private static final Logger LOGGER = LoggerFactory.getLogger(WMSPickRequestServiceImpl.class);
    
    @Autowired
    WMSPickRequestRepo wmsPickRequestRepo;
    
    @Autowired
    WMSPickRequestDtlRepo wmsPickRequestDtlRepo;

    
    @Autowired
    PickRequestRepo pickRequestRepo;
   
    
    @Override
	public List<WMSPickRequestVO> findAllPickRequest(String finYear, String branchCode,String client) {
    	
    	List<WMSPickRequestVO>wmsPickRequestVO= new ArrayList<>();
    	try {
    		wmsPickRequestVO= wmsPickRequestRepo.findAllPickRequestDetails( finYear,  branchCode, client);
    	}
    	catch (Exception e) {
			System.out.println(e.getMessage());
		}
    	return wmsPickRequestVO;
	}

    
    
    
    
    
    
	@Override
	public WMSPickRequestVO getPickRequestById(long id) {
		
		return wmsPickRequestRepo.findById(id).get();
	}
    
    @Override
    @Transactional
    public Map<String, Object> createUpdatePickRequest(WMSPickrequestDTO pickRequestDTO) throws ApplicationException {
        Map<String, Object> response = new HashMap<>();
        
        try {
            WMSPickRequestVO pickRequestVO;
            boolean isNew = ObjectUtils.isEmpty(pickRequestDTO.getId());
            
            if (!isNew) {
                // Update existing record
                LOGGER.info("Updating existing PickRequest with ID: {}", pickRequestDTO.getId());
                Optional<WMSPickRequestVO> existingRequest = wmsPickRequestRepo.findById(pickRequestDTO.getId());
                if (!existingRequest.isPresent()) {
                    throw new ApplicationException("PickRequest not found with ID: " + pickRequestDTO.getId());
                }
                pickRequestVO = existingRequest.get();
                
                // Delete existing details
//                wmsPickRequestDtlRepo.deleteByPickRequestId(pickRequestDTO.getId());
            } else {
                // Create new record
                LOGGER.info("Creating new PickRequest");
                pickRequestVO = new WMSPickRequestVO();
                
                // Generate docId if not provided
                if (ObjectUtils.isEmpty(pickRequestDTO.getDocid())) {
                    String generatedDocId = "PR" + System.currentTimeMillis();
                    pickRequestVO.setDocId(generatedDocId);
                } else {
                    pickRequestVO.setDocId(pickRequestDTO.getDocid());
                }
            }
            
            // Populate header fields
            populateHeaderFields(pickRequestDTO, pickRequestVO);
            
            // Process details
            List<WMSPickrequestdtlVO> details = processDetails(pickRequestDTO, pickRequestVO);
            pickRequestVO.setWmsPickrequestdtlVO(details);
            
            // Calculate totals
//            calculateTotals(pickRequestVO);
            
            // Save the main entity
            WMSPickRequestVO savedPickRequest = wmsPickRequestRepo.save(pickRequestVO);
            
            // Set back reference and save details
            for (WMSPickrequestdtlVO detail : details) {
//                detail.setWmspickRequestVO(savedPickRequest);
            }
            wmsPickRequestDtlRepo.saveAll(details);
            
            response.put("success", true);
            response.put("message", isNew ? "PickRequest created successfully" : "PickRequest updated successfully");
            response.put("data", savedPickRequest);
            
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error saving PickRequest: {}", e.getMessage(), e);
            throw new ApplicationException("Failed to save PickRequest: " + e.getMessage());
        }
        
        return response;
    }

    private void populateHeaderFields(WMSPickrequestDTO dto, WMSPickRequestVO vo) {
        vo.setBuyerRefNo(dto.getBuyerRefNo());
        vo.setBuyerRefDate(dto.getBuyerRefDate());
        vo.setBuyerOrderNo(dto.getBuyerOrderNo());
        vo.setBuyerOrderDate(dto.getBuyerOrderDate());
        vo.setBuyersReference(dto.getBuyersReference());
        vo.setInvoiceNo(dto.getInvoiceNo());
        vo.setClientShortName(dto.getClientShortName());
        vo.setClientName(dto.getClientName());
        vo.setClientAddress(dto.getClientAddress());
        vo.setCustomerShortName(dto.getCustomerShortName());
        vo.setCustomerName(dto.getCustomerName());
        vo.setCustomerAddress(dto.getCustomerAddress());
        vo.setPickOrder(dto.getPickOrder());
        vo.setOutTime(dto.getOutTime());
        vo.setCustomer(dto.getCustomer());
        vo.setClient(dto.getClient());
        vo.setFinYear(dto.getFinYear());
        vo.setBranch(dto.getBranch());
        vo.setBranchCode(dto.getBranchCode());
        vo.setCreatedBy(dto.getCreatedBy());
        
//        if (ObjectUtils.isNotEmpty(dto.getDocdate())) {
//            vo.setDocDate(dto.getDocdate());
//        }
    }

    private List<WMSPickrequestdtlVO> processDetails(WMSPickrequestDTO dto, WMSPickRequestVO vo) throws ApplicationException {
        List<WMSPickrequestdtlVO> details = new ArrayList<>();
        
        if (ObjectUtils.isNotEmpty(dto.getPickRequestDtlDTO())) {
            for (WMSPickrequestdtlDTO detailDTO : dto.getPickRequestDtlDTO()) {
                WMSPickrequestdtlVO detailVO = new WMSPickrequestdtlVO();
                
                // Map detail fields
                detailVO.setPartNo(detailDTO.getPartNo());
                detailVO.setPartDesc(detailDTO.getPartDesc());
                detailVO.setSku(detailDTO.getSku());
                detailVO.setCore(detailDTO.getCore());
                detailVO.setBin(detailDTO.getBin());
                detailVO.setGrnNo(detailDTO.getGrnNo());
                detailVO.setGrnDate(detailDTO.getGrnDate());
                detailVO.setBatchNo(detailDTO.getBatchNo());
                detailVO.setBatchDate(detailDTO.getBatchDate());
                detailVO.setOrderQty(detailDTO.getOrderQty());
                detailVO.setAvailQty(detailDTO.getAvailQty());
                detailVO.setSqty(detailDTO.getSQty());
                detailVO.setRemainQty(detailDTO.getRemainQty());
                detailVO.setSsku(detailDTO.getSku());
                detailVO.setExpDate(detailDTO.getExpDate());
                detailVO.setQcFlag(detailDTO.getQcFlag());
                
                details.add(detailVO);
            }
        }
        
        return details;
    }

//    private void calculateTotals(WMSPickRequestVO vo) {
//        if (vo == null) {
//            return;
//        }
//        
//        int totalOrderQty = 0;
//        int totalPickQty = 0;
//        
//        if (ObjectUtils.isNotEmpty(vo.getWmsPickrequestdtlVO())) {
//            for (WMSPickrequestdtlVO detail : vo.getWmsPickrequestdtlVO()) {
//                if (detail != null) {
//                    Integer orderQty = detail.getOrderQty();
//                    if (orderQty != null) {
//                        totalOrderQty += orderQty;
//                        totalPickQty += orderQty;
//                    }
//                }
//            }
//        }
//        
//        vo.setTotalOrderQty(totalOrderQty);
//        vo.setTotalPickQty(totalPickQty);
//    }















	@Override
	public Map<String, Object> createUpdatePickRequestNew(Long pickRequestHdrId, List<Long> pickRequestDtlId) {
		
		WMSPickRequestVO wmsPickRequestVO= wmsPickRequestRepo.findById(pickRequestHdrId).get();
		List<WMSPickrequestdtlVO>wmsPickrequestdtlVOs=wmsPickRequestDtlRepo.findByWmsPickRequestVO(wmsPickRequestVO);
		for(Long id:pickRequestDtlId) {
			
			WMSPickrequestdtlVO pickrequestdtlVO=wmsPickRequestDtlRepo.findById(id).get();
			pickrequestdtlVO.setQcFlag("T");
			wmsPickrequestdtlVOs.add(pickrequestdtlVO);			
		}
		
		wmsPickRequestVO.setWmsPickrequestdtlVO(wmsPickrequestdtlVOs);
		wmsPickRequestRepo.save(wmsPickRequestVO);
		WMSPickRequestVO wmsPickRequestVO1=wmsPickRequestRepo.findById(pickRequestHdrId).get();
		
		Map<String, Object> response = new HashMap<String, Object>();
		response.put("wmsPickRequestVO", wmsPickRequestVO1);
		return response;
	}


}