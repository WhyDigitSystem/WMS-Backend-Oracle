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

import com.uniworld.wms.dto.MWMSPickrequestDTO;
import com.uniworld.wms.dto.MWMSPickrequestdtlDTO;
import com.uniworld.wms.entity.MWMSPickRequesthdrVO;
import com.uniworld.wms.entity.MWMSPickrequestdtlVO;
import com.uniworld.wms.exception.ApplicationException;
import com.uniworld.wms.repo.MWMSPickRequestDtlRepo;
import com.uniworld.wms.repo.MWMSPickRequestRepo;

@Service
public class MWMSPickRequestServiceImpl implements MWMSPickRequestService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MWMSPickRequestServiceImpl.class);
    
    @Autowired
    MWMSPickRequestRepo mwmsPickRequestRepo;
    
    @Autowired
    MWMSPickRequestDtlRepo mwmsPickRequestDtlRepo;

    @Override
    public List<MWMSPickRequesthdrVO> findAllPickRequest(String finYear, String branchCode, String client) {
        List<MWMSPickRequesthdrVO> mwmsPickRequestVO = new ArrayList<>();
        try {
            mwmsPickRequestVO = mwmsPickRequestRepo.findAllPickRequestDetails(finYear, branchCode, client);
        } catch (Exception e) {
            LOGGER.error("Error finding all pick requests: {}", e.getMessage(), e);
        }
        return mwmsPickRequestVO;
    }

    @Override
    public MWMSPickRequesthdrVO getPickRequestById(long id) {
        return mwmsPickRequestRepo.findById(id).orElse(null);
    }
    
    @Override
    @Transactional
    public Map<String, Object> createUpdatePickRequest(MWMSPickrequestDTO pickRequestDTO) throws ApplicationException {
        Map<String, Object> response = new HashMap<>();
        
        try {
            MWMSPickRequesthdrVO pickRequestVO;
            boolean isNew = ObjectUtils.isEmpty(pickRequestDTO.getId());
            
            if (!isNew) {
                // Update existing record
                LOGGER.info("Updating existing PickRequest with ID: {}", pickRequestDTO.getId());
                Optional<MWMSPickRequesthdrVO> existingRequest = mwmsPickRequestRepo.findById(pickRequestDTO.getId());
                if (!existingRequest.isPresent()) {
                    throw new ApplicationException("PickRequest not found with ID: " + pickRequestDTO.getId());
                }
                pickRequestVO = existingRequest.get();
                
                // Delete existing details
//                mwmsPickRequestDtlRepo.deleteByWmsPickRequestVO(pickRequestVO);
            } else {
                // Create new record
                LOGGER.info("Creating new PickRequest");
                pickRequestVO = new MWMSPickRequesthdrVO();
                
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
            List<MWMSPickrequestdtlVO> details = processDetails(pickRequestDTO, pickRequestVO);
            pickRequestVO.setWmsPickrequestdtlVO(details);
            
            // Calculate totals
            calculateTotals(pickRequestVO);
            
            // Save the main entity
            MWMSPickRequesthdrVO savedPickRequest = mwmsPickRequestRepo.save(pickRequestVO);
            
            // Set back reference and save details
            for (MWMSPickrequestdtlVO detail : details) {
                detail.setWmsPickRequestVO(savedPickRequest);
            }
            mwmsPickRequestDtlRepo.saveAll(details);
            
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

    private void populateHeaderFields(MWMSPickrequestDTO dto, MWMSPickRequesthdrVO vo) {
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
        vo.setSapodnqty(dto.getSapodnqty());
        vo.setWmsorderqty(dto.getWmsorderqty());
        vo.setDiscrepancyqty(dto.getDiscrepancyqty());
//        vo.setDocDate(dto.getDocdate());
//        if (ObjectUtils.isNotEmpty(dto.getDocdate())) {
//            vo.setDocDate(dto.getDocdate());
//        }
    }

    private List<MWMSPickrequestdtlVO> processDetails(MWMSPickrequestDTO dto, MWMSPickRequesthdrVO vo) throws ApplicationException {
        List<MWMSPickrequestdtlVO> details = new ArrayList<>();
        
        if (ObjectUtils.isNotEmpty(dto.getPickRequestDtlDTO())) {
            for (MWMSPickrequestdtlDTO detailDTO : dto.getPickRequestDtlDTO()) {
                MWMSPickrequestdtlVO detailVO = new MWMSPickrequestdtlVO();
                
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
//                detailVO.setSsku(detailDTO.getSsku());
                detailVO.setExpDate(detailDTO.getExpDate());
                detailVO.setQcFlag(detailDTO.getQcFlag());
                detailVO.setSloc(detailDTO.getSloc());
                detailVO.setBatchqi(detailDTO.getBatchqi());
                
                // Set the header reference
                detailVO.setWmsPickRequestVO(vo);
                
                details.add(detailVO);
            }
        }
        
        return details;
    }

    private void calculateTotals(MWMSPickRequesthdrVO vo) {
        if (vo == null) {
            return;
        }
        
        int totalOrderQty = 0;
        int totalPickQty = 0;
        
        if (ObjectUtils.isNotEmpty(vo.getWmsPickrequestdtlVO())) {
            for (MWMSPickrequestdtlVO detail : vo.getWmsPickrequestdtlVO()) {
                if (detail != null) {
                    Integer orderQty = detail.getOrderQty();
                    Integer sqty = detail.getSqty();
                    
                    if (orderQty != null) {
                        totalOrderQty += orderQty;
                    }
                    if (sqty != null) {
                        totalPickQty += sqty;
                    }
                }
            }
        }
        
        // You need to add these fields to your entity or remove this calculation
        // vo.setTotalOrderQty(totalOrderQty);
        // vo.setTotalPickQty(totalPickQty);
    }

    @Override
    public Map<String, Object> createUpdatePickRequestNew(Long pickRequestHdrId, List<Long> pickRequestDtlId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            MWMSPickRequesthdrVO mwmsPickRequestVO = mwmsPickRequestRepo.findById(pickRequestHdrId)
                .orElseThrow(() -> new ApplicationException("PickRequest not found with ID: " + pickRequestHdrId));
            
            List<MWMSPickrequestdtlVO> mwmsPickrequestdtlVOs = mwmsPickRequestDtlRepo.findByWmsPickRequestVO(mwmsPickRequestVO);
            
            for (Long id : pickRequestDtlId) {
                MWMSPickrequestdtlVO pickrequestdtlVO = mwmsPickRequestDtlRepo.findById(id)
                    .orElseThrow(() -> new ApplicationException("PickRequest detail not found with ID: " + id));
                pickrequestdtlVO.setQcFlag("T");
            }
            
            // Save the updated details
            mwmsPickRequestDtlRepo.saveAll(mwmsPickrequestdtlVOs);
            
            // Refresh the entity
            MWMSPickRequesthdrVO updatedPickRequest = mwmsPickRequestRepo.findById(pickRequestHdrId).get();
            
            response.put("success", true);
            response.put("mwmsPickRequestVO", updatedPickRequest);
            
        } catch (Exception e) {
            LOGGER.error("Error in createUpdatePickRequestNew: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Failed to update pick request: " + e.getMessage());
        }
        
        return response;
    }
}