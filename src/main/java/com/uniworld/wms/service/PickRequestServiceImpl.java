package com.uniworld.wms.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.transaction.Transactional;

import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uniworld.wms.dto.MultiplePickDTO;
import com.uniworld.wms.dto.PickRequestDTO;
import com.uniworld.wms.dto.PickRequestDetailsDTO;
import com.uniworld.wms.entity.BuyerOrderVO;
import com.uniworld.wms.entity.BuyerVO;
import com.uniworld.wms.entity.DocumentTypeMappingDetailsVO;
import com.uniworld.wms.entity.HandlingStockOutVO;
import com.uniworld.wms.entity.PickRequestDetailsVO;
import com.uniworld.wms.entity.PickRequestVO;
import com.uniworld.wms.entity.StockDetailsVO;
import com.uniworld.wms.exception.ApplicationException;
import com.uniworld.wms.repo.BuyerOrderRepo;
import com.uniworld.wms.repo.BuyerRepo;
import com.uniworld.wms.repo.ClientRepo;
import com.uniworld.wms.repo.DocumentTypeMappingDetailsRepo;
import com.uniworld.wms.repo.GrnRepo;
import com.uniworld.wms.repo.HandlingStockOutRepo;
import com.uniworld.wms.repo.MaterialRepo;
import com.uniworld.wms.repo.PickRequestDetailsRepo;
import com.uniworld.wms.repo.PickRequestRepo;
import com.uniworld.wms.repo.StockDetailsRepo;

@Service
public class PickRequestServiceImpl implements PickRequestService {

    public static final Logger LOGGER = LoggerFactory.getLogger(PickRequestServiceImpl.class);

    @Autowired
    PickRequestRepo pickRequestRepo;

    @Autowired
    PickRequestDetailsRepo pickRequestDetailsRepo;
    
    @Autowired
    GrnRepo grnRepo;

    @Autowired
    StockDetailsRepo stockDetailsRepo;

    @Autowired
    MaterialRepo materialRepo;

    @Autowired
    BuyerOrderRepo buyerOrderRepo;

    @Autowired
    BuyerRepo buyerRepo;

    @Autowired
    HandlingStockOutRepo handlingStockOutRepo;

    @Autowired
    ClientRepo clientRepo;

    @Autowired
    DocumentTypeMappingDetailsRepo documentTypeMappingDetailsRepo;

    // PickRequest methods
    @Override
    public List<PickRequestVO> getAllPickRequest(Long orgId, String finYear, String branch, String branchCode,
            String client, String warehouse) {
        return pickRequestRepo.findAllPickRequest(orgId, finYear, branch, branchCode, client, warehouse);
    }

    @Override
    public PickRequestVO getPickRequestById(Long id) {
        PickRequestVO pickRequestVO = new PickRequestVO();
        if (ObjectUtils.isNotEmpty(id)) {
            LOGGER.info("Successfully Received PickRequest BY Id : {}", id);
            pickRequestVO = pickRequestRepo.findPickRequestById(id);
        } else {
            LOGGER.info("failed Received PickRequest For All Id.");
        }
        return pickRequestVO;
    }

    @Override
    public Map<String, Object> createUpdatePickRequest(PickRequestDTO pickRequestDTO) throws ApplicationException {

        PickRequestVO pickRequestVO = new PickRequestVO();
        String screenCode = "PR";
        String message;

        if (ObjectUtils.isNotEmpty(pickRequestDTO.getId())) {
            pickRequestVO = pickRequestRepo.findById(pickRequestDTO.getId())
                    .orElseThrow(() -> new ApplicationException("PickRequest not found"));

            DocumentTypeMappingDetailsVO documentTypeMappingDetailsVO = documentTypeMappingDetailsRepo
                    .findByBranchAndClientAndFinYearAndScreenCode(pickRequestDTO.getOrgId(),
                            pickRequestDTO.getFinYear(), pickRequestDTO.getBranchCode(), pickRequestDTO.getClient(),
                            screenCode);
            documentTypeMappingDetailsVO.setLastno(documentTypeMappingDetailsVO.getLastno() + 1);
            documentTypeMappingDetailsRepo.save(documentTypeMappingDetailsVO);
            pickRequestVO.setUpdatedBy(pickRequestDTO.getCreatedBy());
            createUpdatePickRequestVOByPickRequestDTO(pickRequestDTO, pickRequestVO);
            message = "PickRequest Updated Successfully";
        } else {
            pickRequestVO.setCreatedBy(pickRequestDTO.getCreatedBy());
            pickRequestVO.setUpdatedBy(pickRequestDTO.getCreatedBy());

            String pickRequestDocId = pickRequestRepo.getPickRequestDocId(pickRequestDTO.getOrgId(),
                    pickRequestDTO.getFinYear(), pickRequestDTO.getBranchCode(), pickRequestDTO.getClient(),
                    screenCode);
            pickRequestVO.setDocId(pickRequestDocId);
            createUpdatePickRequestVOByPickRequestDTO(pickRequestDTO, pickRequestVO);

            message = "PickRequest Created Successfully";
        }
        PickRequestVO savedPickRequestVO = pickRequestRepo.save(pickRequestVO);

        List<HandlingStockOutVO> handlingStockOutVOs = handlingStockOutRepo.findBySDocid(savedPickRequestVO.getDocId());
        if (handlingStockOutVOs != null) {
            handlingStockOutRepo.deleteAll(handlingStockOutVOs);
        }

        List<PickRequestDetailsVO> pickRequestDetailsListVO = savedPickRequestVO.getPickRequestDetailsVO();
        for (PickRequestDetailsVO PickRequestDetailsVO : pickRequestDetailsListVO) {
            HandlingStockOutVO handlingStockOutVO = new HandlingStockOutVO();
            handlingStockOutVO.setOrgId(savedPickRequestVO.getOrgId());
            handlingStockOutVO.setBranch(savedPickRequestVO.getBranch());
            handlingStockOutVO.setBranchCode(savedPickRequestVO.getBranchCode());
            handlingStockOutVO.setWarehouse(savedPickRequestVO.getWarehouse());
            handlingStockOutVO.setCustomer(savedPickRequestVO.getCustomer());
            handlingStockOutVO.setClient(savedPickRequestVO.getClient());
            handlingStockOutVO.setPartNo(PickRequestDetailsVO.getPartNo());
            handlingStockOutVO.setPartDesc(PickRequestDetailsVO.getPartDesc());
            handlingStockOutVO.setSku(PickRequestDetailsVO.getSku());
            handlingStockOutVO.setBuyerOrderNo(savedPickRequestVO.getBuyerRefNo());
            handlingStockOutVO.setBuyerOrderDate(savedPickRequestVO.getBuyerRefDate());
            handlingStockOutVO.setPickRequestNo(savedPickRequestVO.getDocId());
            handlingStockOutVO.setPickRequestDate(savedPickRequestVO.getDocDate());
            handlingStockOutVO.setBuyerOrdNo(savedPickRequestVO.getBuyerOrderNo());
            handlingStockOutVO.setSDocid(savedPickRequestVO.getDocId());
            handlingStockOutVO.setRpQty(0);
            handlingStockOutVO.setSQty(PickRequestDetailsVO.getPickQty() * -1);
            handlingStockOutVO.setPickQty(PickRequestDetailsVO.getPickQty() * -1);
            handlingStockOutVO.setScreenCode(savedPickRequestVO.getScreenCode());
            handlingStockOutVO.setBuyerOrdDate(savedPickRequestVO.getBuyerOrderDate());
            handlingStockOutRepo.save(handlingStockOutVO);
        }

        List<PickRequestDetailsVO> pickRequestDetailsVOLists = savedPickRequestVO.getPickRequestDetailsVO();
        if (pickRequestDetailsVOLists != null && !pickRequestDetailsVOLists.isEmpty()) {
            if ("Confirm".equals(savedPickRequestVO.getStatus())) {
                for (PickRequestDetailsVO detailsVO : pickRequestDetailsVOLists) {

                    StockDetailsVO stockDetailsVOFrom = new StockDetailsVO();
                    stockDetailsVOFrom.setOrgId(savedPickRequestVO.getOrgId());
                    stockDetailsVOFrom.setFinYear(savedPickRequestVO.getFinYear());
                    stockDetailsVOFrom.setBranch(savedPickRequestVO.getBranch());
                    stockDetailsVOFrom.setBranchCode(savedPickRequestVO.getBranchCode());
                    stockDetailsVOFrom.setWarehouse(savedPickRequestVO.getWarehouse());
                    stockDetailsVOFrom.setCustomer(savedPickRequestVO.getCustomer());
                    stockDetailsVOFrom.setClient(savedPickRequestVO.getClient());
                    stockDetailsVOFrom.setClientCode(
                            clientRepo.getClientCode(savedPickRequestVO.getOrgId(), savedPickRequestVO.getClient()));
                    stockDetailsVOFrom.setCreatedBy(savedPickRequestVO.getUpdatedBy());
                    stockDetailsVOFrom.setRefNo(savedPickRequestVO.getDocId());
                    stockDetailsVOFrom.setRefDate(savedPickRequestVO.getDocDate());
                    stockDetailsVOFrom.setBuyerOrderNo(savedPickRequestVO.getBuyerOrderNo());
                    stockDetailsVOFrom.setUpdatedBy(savedPickRequestVO.getUpdatedBy());
                    stockDetailsVOFrom.setPartno(detailsVO.getPartNo());
                    stockDetailsVOFrom.setPcKey(materialRepo.getParentChildKey(savedPickRequestVO.getOrgId(),
                            savedPickRequestVO.getClient(), detailsVO.getPartNo()));
                    stockDetailsVOFrom.setPartDesc(detailsVO.getPartDesc());
                    stockDetailsVOFrom.setSQty(detailsVO.getPickQty() * -1);
                    stockDetailsVOFrom.setBatch(detailsVO.getBatchNo());
                    stockDetailsVOFrom.setBatchDate(detailsVO.getBatchDate());
                    stockDetailsVOFrom.setExpDate(detailsVO.getExpDate());
                    stockDetailsVOFrom.setStatus(detailsVO.getStatus());
                    stockDetailsVOFrom.setBinClass(detailsVO.getBinClass());
                    stockDetailsVOFrom.setBin(detailsVO.getBin());
                    stockDetailsVOFrom.setGrnNo(detailsVO.getGrnNo());
                    stockDetailsVOFrom.setGrnDate(detailsVO.getGrnDate());
                    stockDetailsVOFrom.setPQty(detailsVO.getPickQty());
                    stockDetailsVOFrom.setPickedQty(detailsVO.getPickQty());
                    stockDetailsVOFrom.setQcFlag(detailsVO.getQcFlag());
                    stockDetailsVOFrom.setBinType(detailsVO.getBinType());
                    stockDetailsVOFrom.setSku(detailsVO.getSku());
                    stockDetailsVOFrom.setBinClass(detailsVO.getBinClass());
                    stockDetailsVOFrom.setCellType(detailsVO.getCellType());
                    stockDetailsVOFrom.setCore(detailsVO.getCore());
                    stockDetailsVOFrom.setSSku(detailsVO.getSku());
                    stockDetailsVOFrom.setSourceScreenCode(savedPickRequestVO.getScreenCode());
                    stockDetailsVOFrom.setSourceScreenName(savedPickRequestVO.getScreenName());
                    stockDetailsVOFrom.setSourceId(detailsVO.getId());
                    stockDetailsVOFrom.setDocId(savedPickRequestVO.getDocId());
                    stockDetailsVOFrom.setDocDate(savedPickRequestVO.getDocDate()); 
                    stockDetailsRepo.save(stockDetailsVOFrom);
                }
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("pickRequestVO", pickRequestVO);
        response.put("message", message);
        return response;
    }

    private void createUpdatePickRequestVOByPickRequestDTO(PickRequestDTO pickRequestDTO, PickRequestVO pickRequestVO)
            throws ApplicationException {

        BuyerOrderVO buyerOrderVO = buyerOrderRepo.findByDocId(pickRequestDTO.getBuyerOrderNo());
        if ("Confirm".equals(pickRequestDTO.getStatus())) {
            buyerOrderVO.setFreeze(true);
        } else {
            buyerOrderVO.setFreeze(false);
        }
        buyerOrderRepo.save(buyerOrderVO);

        if ("Confirm".equals(pickRequestDTO.getStatus())) {
            pickRequestVO.setFreeze(true);
        } else {
            pickRequestVO.setFreeze(false);
        }
        pickRequestVO.setBuyerRefNo(pickRequestDTO.getBuyerRefNo());
        pickRequestVO.setBuyerRefDate(pickRequestDTO.getBuyerRefDate());
        pickRequestVO.setBuyerOrderNo(pickRequestDTO.getBuyerOrderNo());
        pickRequestVO.setBuyerOrderDate(pickRequestDTO.getBuyerOrderDate());
        pickRequestVO.setBuyersReference(pickRequestDTO.getBuyersReference());
        pickRequestVO.setInvoiceNo(pickRequestDTO.getInvoiceNo());
        pickRequestVO.setClientShortName(pickRequestDTO.getClientShortName());
        pickRequestVO.setClientName(pickRequestDTO.getClientName());
        pickRequestVO.setClientAddress(pickRequestDTO.getClientAddress());
        pickRequestVO.setCustomerShortName(pickRequestDTO.getCustomerShortName());
        pickRequestVO.setCustomerName(pickRequestDTO.getCustomerName());
        pickRequestVO.setCustomerAddress(pickRequestDTO.getCustomerAddress());
        pickRequestVO.setPickOrder(pickRequestDTO.getPickOrder());
        pickRequestVO.setOutTime(pickRequestDTO.getOutTime());
        pickRequestVO.setOrgId(pickRequestDTO.getOrgId());
        pickRequestVO.setCustomer(pickRequestDTO.getCustomer());
        pickRequestVO.setClient(pickRequestDTO.getClient());
        pickRequestVO.setFinYear(pickRequestDTO.getFinYear());
        pickRequestVO.setBranch(pickRequestDTO.getBranch());
        pickRequestVO.setBranchCode(pickRequestDTO.getBranchCode());
        pickRequestVO.setWarehouse(pickRequestDTO.getWarehouse());
        pickRequestVO.setCreatedBy(pickRequestDTO.getCreatedBy());
        pickRequestVO.setStatus(pickRequestDTO.getStatus());

        int totalPickQty = 0;
        int totalOrderQty = buyerOrderRepo.getTotalOrderQty(pickRequestDTO.getBuyerOrderNo());

        if (ObjectUtils.isNotEmpty(pickRequestVO.getId())) {
            List<PickRequestDetailsVO> pickRequestDetailsVO1 = pickRequestDetailsRepo
                    .findByPickRequestVO(pickRequestVO);
            pickRequestDetailsRepo.deleteAll(pickRequestDetailsVO1);
        }

        List<PickRequestDetailsVO> pickRequestDetailsVOs = new ArrayList<>();
        for (PickRequestDetailsDTO pickRequestDetailsDTO : pickRequestDTO.getPickRequestDetailsDTO()) {
            PickRequestDetailsVO pickRequestDetailsVO = new PickRequestDetailsVO();
            pickRequestDetailsVO.setPartNo(pickRequestDetailsDTO.getPartNo());
            pickRequestDetailsVO.setPartDesc(pickRequestDetailsDTO.getPartDesc());
            pickRequestDetailsVO.setSku(pickRequestDetailsDTO.getSku());
            pickRequestDetailsVO.setCore(pickRequestDetailsDTO.getCore());
            pickRequestDetailsVO.setBin(pickRequestDetailsDTO.getBin());
            pickRequestDetailsVO.setBatchNo(pickRequestDetailsDTO.getBatchNo());
            pickRequestDetailsVO.setBatchDate(pickRequestDetailsDTO.getBatchDate());
            pickRequestDetailsVO.setOrderQty(pickRequestDetailsDTO.getOrderQty());
            int avlqty = pickRequestRepo.getAvlQty(pickRequestDTO.getOrgId(), pickRequestDTO.getBranchCode(),
                    pickRequestDTO.getWarehouse(), pickRequestDTO.getClient(), pickRequestDetailsDTO.getBin(),
                    pickRequestDetailsDTO.getPartNo(), pickRequestDetailsDTO.getGrnNo(),
                    pickRequestDetailsDTO.getBatchNo());
            if (avlqty >= pickRequestDetailsDTO.getPickQty()) {
                pickRequestDetailsVO.setPickQty(pickRequestDetailsDTO.getPickQty());
                pickRequestDetailsVO.setAvailQty(pickRequestDetailsDTO.getAvailQty());
                pickRequestDetailsVO.setPickQtyPerBin(pickRequestDetailsDTO.getPickQty());
                int remainqty = pickRequestDetailsDTO.getAvailQty() - pickRequestDetailsDTO.getPickQty();
                pickRequestDetailsVO.setRemainingQty(remainqty);
                totalPickQty = totalPickQty + pickRequestDetailsDTO.getPickQty();
            } else {
                throw new ApplicationException("Pick Qty Should not More then AvailQty");
            }
            pickRequestDetailsVO.setRemarks(pickRequestDetailsDTO.getRemarks());
            pickRequestDetailsVO.setBinClass(pickRequestDetailsDTO.getBinClass());
            pickRequestDetailsVO.setCellType(pickRequestDetailsDTO.getCellType());
            pickRequestDetailsVO.setSsku(pickRequestDetailsDTO.getSku());
            pickRequestDetailsVO.setStockDate(pickRequestDetailsDTO.getStockDate());
            pickRequestDetailsVO.setBinType(pickRequestDetailsDTO.getBinType());
            pickRequestDetailsVO.setExpDate(pickRequestDetailsDTO.getExpDate());
            pickRequestDetailsVO.setStatus("R");
            pickRequestDetailsVO.setQcFlag(pickRequestDetailsDTO.getQcFlag());
            pickRequestDetailsVO.setGrnNo(pickRequestDetailsDTO.getGrnNo());
            pickRequestDetailsVO.setGrnDate(pickRequestDetailsDTO.getGrnDate());
            pickRequestDetailsVO.setStockDate(pickRequestDetailsDTO.getStockDate());
            pickRequestDetailsVO.setPickRequestVO(pickRequestVO);
            pickRequestDetailsVOs.add(pickRequestDetailsVO);
        }
        pickRequestVO.setTotalPickQty(totalPickQty);
        pickRequestVO.setTotalOrderQty(totalOrderQty);
        pickRequestVO.setPickRequestDetailsVO(pickRequestDetailsVOs);
    }

    @Override
    public String getPickRequestDocId(Long orgId, String finYear, String branch, String branchCode, String client) {
        String ScreenCode = "PR";
        String result = pickRequestRepo.getPickRequestDocId(orgId, finYear, branchCode, client, ScreenCode);
        return result;
    }

    @Override
    @Transactional
    public List<BuyerOrderVO> getBuyerRefNoFromBuyerOrderForPickRequest(Long orgId, String finYear, String branchCode,
            String warehouse, String client) {
        return buyerOrderRepo.findBuyerRefNoFromBuyerOrderForPickRequest(orgId, finYear, branchCode, warehouse, client);
    }

    @Override
    public List<Map<String, Object>> getFillGridDetailsForPickRequest(Long orgId, String branchCode, String client,
            String buyerOrderDocId, String pickRequestDocId, String pickStatus) {
        
        // Handle null values to prevent issues
        String actualPickRequestDocId = (pickRequestDocId == null) ? "" : pickRequestDocId;
        String actualPickStatus = (pickStatus == null) ? "" : pickStatus;
        
        Set<Object[]> getFillDetails = pickRequestRepo.getPickRequestFillDetails(orgId, branchCode, client,
                buyerOrderDocId, actualPickRequestDocId, actualPickStatus);
        
        return fillDetails(getFillDetails);
    }

    private List<Map<String, Object>> fillDetails(Set<Object[]> getFillDetails) {
        List<Map<String, Object>> details = new ArrayList<>();
        for (Object[] gridDetails : getFillDetails) {
            Map<String, Object> mapDetails = new HashMap<>();
            mapDetails.put("partNo", gridDetails[0] != null ? gridDetails[0].toString() : "");
            mapDetails.put("partDesc", gridDetails[1] != null ? gridDetails[1].toString() : "");
            mapDetails.put("sku", gridDetails[2] != null ? gridDetails[2].toString() : "");
            mapDetails.put("grnNo", gridDetails[3] != null ? gridDetails[3].toString() : "");
            mapDetails.put("grnDate", gridDetails[4] != null ? gridDetails[4].toString() : "");
            mapDetails.put("batchNo", gridDetails[5] != null ? gridDetails[5].toString() : null);
            mapDetails.put("batchDate", gridDetails[6] != null ? gridDetails[6].toString() : null);
            mapDetails.put("pickQty", gridDetails[7] != null ? Integer.parseInt(gridDetails[7].toString()) : 0);
            mapDetails.put("binClass", gridDetails[8] != null ? gridDetails[8].toString() : "");
            mapDetails.put("binType", gridDetails[9] != null ? gridDetails[9].toString() : "");
            mapDetails.put("bin", gridDetails[10] != null ? gridDetails[10].toString() : "");
            mapDetails.put("cellType", gridDetails[11] != null ? gridDetails[11].toString() : "");
            mapDetails.put("core", gridDetails[12] != null ? gridDetails[12].toString() : "");
            mapDetails.put("expDate", gridDetails[13] != null ? gridDetails[13].toString() : "");
            mapDetails.put("tn", gridDetails[14] != null ? gridDetails[14].toString() : "");
            mapDetails.put("orderQty", gridDetails[15] != null ? Integer.parseInt(gridDetails[15].toString()) : 0);
            mapDetails.put("remainOrderQty",
                    gridDetails[16] != null ? Integer.parseInt(gridDetails[16].toString()) : 0);
            mapDetails.put("availQty", gridDetails[17] != null ? Integer.parseInt(gridDetails[17].toString()) : 0);
            mapDetails.put("prpQty", gridDetails[18] != null ? Integer.parseInt(gridDetails[18].toString()) : 0);
            mapDetails.put("trpQty", gridDetails[19] != null ? Integer.parseInt(gridDetails[19].toString()) : 0);
            mapDetails.put("qcFlag", gridDetails[20] != null ? gridDetails[20].toString() : "");
            mapDetails.put("stockDate", gridDetails[21] != null ? gridDetails[21].toString() : "");
            mapDetails.put("id", gridDetails[22] != null ? gridDetails[22].toString() : "");
            details.add(mapDetails);
        }
        return details;
    }

    @Override
    public List<Map<String, Object>> getPendingBuyerOrderDetailsForPickRequest(Long orgId, String finYear,
            String branchCode, String warehouse, String client) {
        Set<Object[]> getBODetails = buyerOrderRepo.getPendingBuyerOrderDetails(orgId, finYear, branchCode, warehouse,
                client);
        return fillPendingBODetails(getBODetails);
    }

    private List<Map<String, Object>> fillPendingBODetails(Set<Object[]> getBODetails) {
        List<Map<String, Object>> details = new ArrayList<>();
        for (Object[] gridDetails : getBODetails) {
            Map<String, Object> mapDetails = new HashMap<>();
            mapDetails.put("buyerOrderNo", gridDetails[0] != null ? gridDetails[0].toString() : "");
            mapDetails.put("buyerOrderDate", gridDetails[1] != null ? gridDetails[1].toString() : "");
            mapDetails.put("buyerRefNo", gridDetails[2] != null ? gridDetails[2].toString() : "");
            mapDetails.put("buyerRefDate", gridDetails[3] != null ? gridDetails[3].toString() : "");
            mapDetails.put("buyersReference", gridDetails[4] != null ? gridDetails[4].toString() : "");
            mapDetails.put("buyersReferenceDate", gridDetails[5] != null ? gridDetails[5].toString() : "");
            mapDetails.put("invoiceNo", gridDetails[6] != null ? gridDetails[6].toString() : "");
            mapDetails.put("clientName", gridDetails[7] != null ? gridDetails[7].toString() : "");
            mapDetails.put("clientShortName", gridDetails[8] != null ? gridDetails[8].toString() : "");
            mapDetails.put("customerName", gridDetails[9] != null ? gridDetails[9].toString() : "");
            mapDetails.put("customerShortName", gridDetails[10] != null ? gridDetails[10].toString() : "");
            mapDetails.put("sno", gridDetails[11] != null ? gridDetails[11].toString() : "");
            details.add(mapDetails);
        }
        return details;
    }

  
    
    
    @Override
    @Transactional
    public Map<String, Object> createMultiplePickRequest(List<MultiplePickDTO> multiplePickDTO1)
            throws ApplicationException {
        String message = null;
        int successCount = 0;
        int failedCount = 0;
        List<String> processedOrders = new ArrayList<>();
        
        LOGGER.info("Starting to process {} orders", multiplePickDTO1.size());
        
        for (MultiplePickDTO multiplePickDTO : multiplePickDTO1) {
            try {
                LOGGER.info("Processing order: {}", multiplePickDTO.getBuyerOrderNo());
                
                // First, validate and prepare the pick request
                PickRequestVO pickRequestVO = saveFillGridDetails(multiplePickDTO);
                
                // Set common properties
                pickRequestVO.setCreatedBy(multiplePickDTO.getCreatedBy());
                pickRequestVO.setUpdatedBy(multiplePickDTO.getCreatedBy());
                pickRequestVO.setDocDate(LocalDate.now()); // Add current date
                
                String screenCode = "PR";
                String pickRequestDocId = pickRequestRepo.getPickRequestDocId(multiplePickDTO.getOrgId(),
                        multiplePickDTO.getFinYear(), multiplePickDTO.getBranchCode(), multiplePickDTO.getClient(),
                        screenCode);
                pickRequestVO.setDocId(pickRequestDocId);
                
                // Update document numbering
                DocumentTypeMappingDetailsVO documentTypeMappingDetailsVO = documentTypeMappingDetailsRepo
                        .findByBranchAndClientAndFinYearAndScreenCode(multiplePickDTO.getOrgId(),
                                multiplePickDTO.getFinYear(), multiplePickDTO.getBranchCode(), multiplePickDTO.getClient(),
                                screenCode);
                if (documentTypeMappingDetailsVO != null) {
                    documentTypeMappingDetailsVO.setLastno(documentTypeMappingDetailsVO.getLastno() + 1);
                    documentTypeMappingDetailsRepo.save(documentTypeMappingDetailsVO);
                }

                // Save the pick request
                PickRequestVO savedPickRequestVO = pickRequestRepo.save(pickRequestVO);

                // Handle stock out records
                List<HandlingStockOutVO> handlingStockOutVOs = handlingStockOutRepo
                        .findBySDocid(savedPickRequestVO.getDocId());
                if (handlingStockOutVOs != null) {
                    handlingStockOutRepo.deleteAll(handlingStockOutVOs);
                }

                List<PickRequestDetailsVO> pickRequestDetailsListVO = savedPickRequestVO.getPickRequestDetailsVO();
                for (PickRequestDetailsVO pickRequestDetailsVO : pickRequestDetailsListVO) {
                    HandlingStockOutVO handlingStockOutVO = new HandlingStockOutVO();
                    handlingStockOutVO.setOrgId(savedPickRequestVO.getOrgId());
                    handlingStockOutVO.setBranch(savedPickRequestVO.getBranch());
                    handlingStockOutVO.setBranchCode(savedPickRequestVO.getBranchCode());
                    handlingStockOutVO.setWarehouse(savedPickRequestVO.getWarehouse());
                    handlingStockOutVO.setCustomer(savedPickRequestVO.getCustomer());
                    handlingStockOutVO.setClient(savedPickRequestVO.getClient());
                    handlingStockOutVO.setPartNo(pickRequestDetailsVO.getPartNo());
                    handlingStockOutVO.setPartDesc(pickRequestDetailsVO.getPartDesc());
                    handlingStockOutVO.setSku(pickRequestDetailsVO.getSku());
                    handlingStockOutVO.setBuyerOrderNo(savedPickRequestVO.getBuyerRefNo());
                    handlingStockOutVO.setBuyerOrderDate(savedPickRequestVO.getBuyerRefDate());
                    handlingStockOutVO.setPickRequestNo(savedPickRequestVO.getDocId());
                    handlingStockOutVO.setPickRequestDate(savedPickRequestVO.getDocDate());
                    handlingStockOutVO.setBuyerOrdNo(savedPickRequestVO.getBuyerOrderNo());
                    handlingStockOutVO.setSDocid(savedPickRequestVO.getDocId());
                    handlingStockOutVO.setRpQty(0);
                    handlingStockOutVO.setSQty(pickRequestDetailsVO.getPickQty() * -1);
                    handlingStockOutVO.setPickQty(pickRequestDetailsVO.getPickQty() * -1);
                    handlingStockOutVO.setScreenCode(savedPickRequestVO.getScreenCode());
                    handlingStockOutVO.setBuyerOrdDate(savedPickRequestVO.getBuyerOrderDate());
                    handlingStockOutRepo.save(handlingStockOutVO);
                }

                // Handle stock details if status is Confirm
                if ("Confirm".equals(savedPickRequestVO.getStatus())) {
                    handleStockDetailsForConfirmedPick(savedPickRequestVO);
                }

                successCount++;
                processedOrders.add(multiplePickDTO.getBuyerOrderNo() + " - Success");
                LOGGER.info("Successfully processed order: {}", multiplePickDTO.getBuyerOrderNo());
                
            } catch (Exception e) {
                failedCount++;
                String errorMsg = "Failed to process order: " + multiplePickDTO.getBuyerOrderNo() + " - " + e.getMessage();
                processedOrders.add(errorMsg);
                LOGGER.error(errorMsg, e);
            }
        }

        // Create appropriate message based on results
        if (successCount == multiplePickDTO1.size()) {
            message = "All " + successCount + " PickRequests Created Successfully";
        } else if (failedCount == multiplePickDTO1.size()) {
            message = "All " + failedCount + " PickRequests Failed";
        } else {
            message = "Processed " + successCount + " successfully, " + failedCount + " failed";
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", message);
        response.put("successCount", successCount);
        response.put("failedCount", failedCount);
        response.put("processedOrders", processedOrders);
        response.put("status", successCount > 0);
        
        LOGGER.info("Processing completed: {}", message);
        return response;
    }

    private void handleStockDetailsForConfirmedPick(PickRequestVO savedPickRequestVO) {
        List<PickRequestDetailsVO> pickRequestDetailsVOLists = savedPickRequestVO.getPickRequestDetailsVO();
        if (pickRequestDetailsVOLists != null && !pickRequestDetailsVOLists.isEmpty()) {
            for (PickRequestDetailsVO detailsVO : pickRequestDetailsVOLists) {
                StockDetailsVO stockDetailsVOFrom = new StockDetailsVO();
                stockDetailsVOFrom.setOrgId(savedPickRequestVO.getOrgId());
                stockDetailsVOFrom.setFinYear(savedPickRequestVO.getFinYear());
                stockDetailsVOFrom.setBranch(savedPickRequestVO.getBranch());
                stockDetailsVOFrom.setBranchCode(savedPickRequestVO.getBranchCode());
                stockDetailsVOFrom.setWarehouse(savedPickRequestVO.getWarehouse());
                stockDetailsVOFrom.setCustomer(savedPickRequestVO.getCustomer());
                stockDetailsVOFrom.setClient(savedPickRequestVO.getClient());
                stockDetailsVOFrom.setClientCode(
                        clientRepo.getClientCode(savedPickRequestVO.getOrgId(), savedPickRequestVO.getClient()));
                stockDetailsVOFrom.setCreatedBy(savedPickRequestVO.getUpdatedBy());
                stockDetailsVOFrom.setRefNo(savedPickRequestVO.getDocId());
                stockDetailsVOFrom.setRefDate(savedPickRequestVO.getDocDate());
                stockDetailsVOFrom.setBuyerOrderNo(savedPickRequestVO.getBuyerOrderNo());
                stockDetailsVOFrom.setUpdatedBy(savedPickRequestVO.getUpdatedBy());
                stockDetailsVOFrom.setPartno(detailsVO.getPartNo());
                stockDetailsVOFrom.setPcKey(materialRepo.getParentChildKey(savedPickRequestVO.getOrgId(),
                        savedPickRequestVO.getClient(), detailsVO.getPartNo()));
                stockDetailsVOFrom.setPartDesc(detailsVO.getPartDesc());
                stockDetailsVOFrom.setSQty(detailsVO.getPickQty() * -1);
                stockDetailsVOFrom.setBatch(detailsVO.getBatchNo());
                stockDetailsVOFrom.setBatchDate(detailsVO.getBatchDate());
                stockDetailsVOFrom.setExpDate(detailsVO.getExpDate());
                stockDetailsVOFrom.setStatus(detailsVO.getStatus());
                stockDetailsVOFrom.setBinClass(detailsVO.getBinClass());
                stockDetailsVOFrom.setBin(detailsVO.getBin());
                stockDetailsVOFrom.setGrnNo(detailsVO.getGrnNo());
                stockDetailsVOFrom.setGrnDate(detailsVO.getGrnDate());
                stockDetailsVOFrom.setPQty(detailsVO.getPickQty());
                stockDetailsVOFrom.setCQty(0);
                stockDetailsVOFrom.setPickedQty(detailsVO.getPickQty());
                stockDetailsVOFrom.setQcFlag(detailsVO.getQcFlag());
                stockDetailsVOFrom.setBinType(detailsVO.getBinType());
                stockDetailsVOFrom.setSku(detailsVO.getSku());
                stockDetailsVOFrom.setBinClass(detailsVO.getBinClass());
                stockDetailsVOFrom.setCellType(detailsVO.getCellType());
                stockDetailsVOFrom.setCore(detailsVO.getCore());
                stockDetailsVOFrom.setSSku(detailsVO.getSku());
                stockDetailsVOFrom.setSourceScreenCode(savedPickRequestVO.getScreenCode());
                stockDetailsVOFrom.setSourceScreenName(savedPickRequestVO.getScreenName());
                stockDetailsVOFrom.setSourceId(detailsVO.getId());
                stockDetailsVOFrom.setDocId(savedPickRequestVO.getDocId());
                stockDetailsVOFrom.setDocDate(savedPickRequestVO.getDocDate()); 
                stockDetailsRepo.save(stockDetailsVOFrom);
            }
        }
    }

    private PickRequestVO saveFillGridDetails(MultiplePickDTO multiplePickDTO) throws ApplicationException {
        PickRequestVO pickRequestVO = new PickRequestVO();
        
        BuyerOrderVO buyerOrderVO = buyerOrderRepo.findByDocId(multiplePickDTO.getBuyerOrderNo());
        if (buyerOrderVO == null) {
            throw new ApplicationException("BuyerOrder not found for: " + multiplePickDTO.getBuyerOrderNo());
        }
        
        // Set basic properties
        pickRequestVO.setBuyerRefNo(multiplePickDTO.getBuyerRefNo());
        pickRequestVO.setBuyerRefDate(multiplePickDTO.getBuyerRefDate());
        pickRequestVO.setBuyerOrderNo(multiplePickDTO.getBuyerOrderNo());
        pickRequestVO.setBuyerOrderDate(multiplePickDTO.getBuyerOrderDate());
        pickRequestVO.setBuyersReference(multiplePickDTO.getBuyersReference());
        pickRequestVO.setInvoiceNo(multiplePickDTO.getInvoiceNo());
        pickRequestVO.setClientShortName(multiplePickDTO.getClientShortName());
        pickRequestVO.setClientName(multiplePickDTO.getClientName());
        pickRequestVO.setCustomerShortName(multiplePickDTO.getCustomerShortName());
        pickRequestVO.setCustomerName(multiplePickDTO.getCustomerName());
        pickRequestVO.setPickOrder("FIFO");
        pickRequestVO.setOrgId(multiplePickDTO.getOrgId());
        pickRequestVO.setCustomer(multiplePickDTO.getCustomer());
        pickRequestVO.setClient(multiplePickDTO.getClient());
        pickRequestVO.setFinYear(multiplePickDTO.getFinYear());
        pickRequestVO.setBranch(multiplePickDTO.getBranch());
        pickRequestVO.setBranchCode(multiplePickDTO.getBranchCode());
        pickRequestVO.setWarehouse(multiplePickDTO.getWarehouse());
        pickRequestVO.setStatus("Confirm");
        pickRequestVO.setFreeze(false);
        pickRequestVO.setScreenCode("PR");
        pickRequestVO.setScreenName("Pick Request");

        // Set addresses
        BuyerVO buyerVO = buyerRepo.findByBuyerAndOrgId(multiplePickDTO.getClientName(), multiplePickDTO.getOrgId());
        if (buyerVO != null) {
            pickRequestVO.setClientAddress(buyerVO.getAddressLine1() + "," + buyerVO.getAddressLine2() + "," + buyerVO.getCity()
                    + "," + buyerVO.getState() + "," + buyerVO.getCountry() + "," + buyerVO.getZipCode());
        }

        BuyerVO buyerVO1 = buyerRepo.findByBuyerAndOrgId(multiplePickDTO.getCustomerName(), multiplePickDTO.getOrgId());
        if (buyerVO1 != null) {
            pickRequestVO.setCustomerAddress(
                    buyerVO1.getAddressLine1() + "," + buyerVO1.getAddressLine2() + "," + buyerVO1.getCity() + ","
                            + buyerVO1.getState() + "," + buyerVO1.getCountry() + "," + buyerVO1.getZipCode());
        }

        // Get fill details
        List<Map<String, Object>> fillDetails = getFillGridDetailsForPickRequest(
                multiplePickDTO.getOrgId(),
                multiplePickDTO.getBranchCode(), 
                multiplePickDTO.getClient(), 
                multiplePickDTO.getBuyerOrderNo(),
                null, 
                "Confirm"
        );

        if (fillDetails == null || fillDetails.isEmpty()) {
            throw new ApplicationException("No fill details found for Buyer Order: " + multiplePickDTO.getBuyerOrderNo());
        }

        // Process details
        List<PickRequestDetailsVO> pickRequestDetailsVOs = new ArrayList<>();
        int totalPickQty = 0;
        int totalOrderQty = buyerOrderRepo.getTotalOrderQty(multiplePickDTO.getBuyerOrderNo());

        for (Map<String, Object> detailsMap : fillDetails) {
            PickRequestDetailsVO pickRequestDetailsVO = createPickRequestDetailVO(detailsMap, pickRequestVO);
            pickRequestDetailsVOs.add(pickRequestDetailsVO);
            totalPickQty += pickRequestDetailsVO.getPickQty();
        }

        pickRequestVO.setTotalPickQty(totalPickQty);
        pickRequestVO.setTotalOrderQty(totalOrderQty);
        pickRequestVO.setPickRequestDetailsVO(pickRequestDetailsVOs);

        return pickRequestVO;
    }

    private PickRequestDetailsVO createPickRequestDetailVO(Map<String, Object> detailsMap, PickRequestVO pickRequestVO) 
            throws ApplicationException {
        
        PickRequestDetailsVO pickRequestDetailsVO = new PickRequestDetailsVO();
        
        // Set basic properties
        pickRequestDetailsVO.setPartNo(getStringValue(detailsMap, "partNo"));
        pickRequestDetailsVO.setPartDesc(getStringValue(detailsMap, "partDesc"));
        pickRequestDetailsVO.setSku(getStringValue(detailsMap, "sku"));
        pickRequestDetailsVO.setCore(getStringValue(detailsMap, "core"));
        pickRequestDetailsVO.setBin(getStringValue(detailsMap, "bin"));
        pickRequestDetailsVO.setBatchNo(getStringValue(detailsMap, "batchNo"));
        pickRequestDetailsVO.setOrderQty(getIntValue(detailsMap, "orderQty"));
        pickRequestDetailsVO.setBinClass(getStringValue(detailsMap, "binClass"));
        pickRequestDetailsVO.setCellType(getStringValue(detailsMap, "cellType"));
        pickRequestDetailsVO.setSsku(getStringValue(detailsMap, "sku"));
        pickRequestDetailsVO.setBinType(getStringValue(detailsMap, "binType"));
        pickRequestDetailsVO.setStatus("R");
        pickRequestDetailsVO.setQcFlag(getStringValue(detailsMap, "qcFlag"));
        pickRequestDetailsVO.setGrnNo(getStringValue(detailsMap, "grnNo"));
        pickRequestDetailsVO.setRemarks("");
        pickRequestDetailsVO.setPickRequestVO(pickRequestVO);

        // Set dates
        setDateFieldWithFormat(detailsMap, "batchDate", pickRequestDetailsVO::setBatchDate);
        setDateFieldWithFormat(detailsMap, "stockDate", pickRequestDetailsVO::setStockDate);
        setDateFieldWithFormat(detailsMap, "expDate", pickRequestDetailsVO::setExpDate);
        setDateFieldWithFormat(detailsMap, "grnDate", pickRequestDetailsVO::setGrnDate);

        // Validate and set quantities
        int availQty = getIntValue(detailsMap, "availQty");
        int pickQty = getIntValue(detailsMap, "pickQty");
        
        if (availQty >= pickQty) {
            pickRequestDetailsVO.setPickQty(pickQty);
            pickRequestDetailsVO.setAvailQty(availQty);
            pickRequestDetailsVO.setPickQtyPerBin(pickQty);
            pickRequestDetailsVO.setRemainingQty(availQty - pickQty);
        } else {
            throw new ApplicationException("Pick Qty (" + pickQty + ") should not be more than AvailQty (" + availQty + 
                    ") for part: " + getStringValue(detailsMap, "partNo") + " in bin: " + getStringValue(detailsMap, "bin"));
        }

        return pickRequestDetailsVO;
    }

 // New method to handle date parsing with multiple formats
    private void setDateFieldWithFormat(Map<String, Object> map, String key, java.util.function.Consumer<LocalDate> setter) {
        if (map.get(key) != null && !map.get(key).toString().isEmpty()) {
            try {
                String dateStr = map.get(key).toString();
                LocalDate date = parseDateString(dateStr);
                setter.accept(date);
            } catch (Exception e) {
                LOGGER.warn("Failed to parse date for key {}: {}", key, map.get(key), e);
                // Don't set the date if parsing fails
            }
        }
    }
    
 // Method to parse date strings in various formats
    private LocalDate parseDateString(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        
        // Try different date formats
        DateTimeFormatter[] formatters = {
            DateTimeFormatter.ISO_LOCAL_DATE, // YYYY-MM-DD
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd")
        };
        
        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalDate.parse(dateStr, formatter);
            } catch (Exception e) {
                // Try next format
                continue;
            }
        }
        
        // If all formats fail, try to parse as timestamp (common in database results)
        try {
            // Handle timestamps like "2023-10-15 00:00:00.0"
            if (dateStr.contains(" ")) {
                String datePart = dateStr.split(" ")[0];
                return LocalDate.parse(datePart, DateTimeFormatter.ISO_LOCAL_DATE);
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to parse date string as timestamp: {}", dateStr, e);
        }
        
        throw new IllegalArgumentException("Unable to parse date: " + dateStr);
    }
    
    // Helper methods
    private String getStringValue(Map<String, Object> map, String key) {
        return map.get(key) != null ? map.get(key).toString() : "";
    }

    private int getIntValue(Map<String, Object> map, String key) {
        try {
            return map.get(key) != null ? Integer.parseInt(map.get(key).toString()) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void setDateField(Map<String, Object> map, String key, java.util.function.Consumer<LocalDate> setter) {
        if (map.get(key) != null && !map.get(key).toString().isEmpty()) {
            try {
                LocalDate date = LocalDate.parse(map.get(key).toString());
                setter.accept(date);
            } catch (Exception e) {
                // Log warning but continue
                LOGGER.warn("Failed to parse date for key {}: {}", key, map.get(key));
            }
        }
    }
    @Override
	public List<Map<String, Object>> getPicrequestDashboard(Long orgId, String branchCode, String client,
			String month, String finyear) {
		Set<Object[]> resultq = pickRequestRepo.getPicrequestDashboard(orgId, branchCode,client,month, finyear);
		return getPicrequest(resultq);
	}

	private List<Map<String, Object>> getPicrequest(Set<Object[]> resultq) {
		List<Map<String, Object>> details1 = new ArrayList<>();
		for (Object[] fs : resultq) {
			Map<String, Object> part = new HashMap<>();
			part.put("pickNo", fs[0] != null ? fs[0].toString() : "");
			part.put("orderQty", fs[1] != null ? Integer.parseInt(fs[1].toString()):0);
			part.put("pickQty", fs[2] != null ? Integer.parseInt(fs[2].toString()):0);
			part.put("status", fs[3] != null ? fs[3].toString() : "");

			details1.add(part);
		}
		return details1;

	}
	
	

	@Override
	public Map<String, Object> createUpdatePickRequestNew(Long pickRequestHdrId, List<Long> pickRequestDtlId) {
		
		PickRequestVO pickRequestVO= pickRequestRepo.findById(pickRequestHdrId).get();
		List<PickRequestDetailsVO>pickrequestdtlVOs=pickRequestDetailsRepo.findByPickRequestVO(pickRequestVO);
		for(Long id:pickRequestDtlId) {
			
			PickRequestDetailsVO pickrequestdtlVO=pickRequestDetailsRepo.findById(id).get();
			pickrequestdtlVO.setQcFlag("T");
			pickrequestdtlVOs.add(pickrequestdtlVO);			
		}
		
		pickRequestVO.setPickRequestDetailsVO(pickrequestdtlVOs);
		pickRequestRepo.save(pickRequestVO);
		PickRequestVO pickRequestVO1=pickRequestRepo.findById(pickRequestHdrId).get();
		
		Map<String, Object> response = new HashMap<String, Object>();
		response.put("pickRequestVO", pickRequestVO1);
		return response;
	}


}