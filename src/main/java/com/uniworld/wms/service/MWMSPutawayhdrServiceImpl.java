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

import com.uniworld.wms.dto.MWMSPutawaydtlDTO;
import com.uniworld.wms.dto.MWMSPutawayhdrDTO;
import com.uniworld.wms.entity.MWMSPutawaydtlVO;
import com.uniworld.wms.entity.MWMSPutawayhdrVO;
import com.uniworld.wms.exception.ApplicationException;
import com.uniworld.wms.repo.MWMSPutawaydtlRepo;
import com.uniworld.wms.repo.MWMSPutawayhdrRepo;


@Service
	public class MWMSPutawayhdrServiceImpl  implements MWMSPutawayhdrService{

    private static final Logger LOGGER = LoggerFactory.getLogger(MWMSPutawayhdrServiceImpl.class);
    
    @Autowired
    MWMSPutawayhdrRepo mwmsPutawayhdrRepo;
    
    @Autowired
    MWMSPutawaydtlRepo mwmsPutawaydtlRepo;

    @Override
    public List<MWMSPutawayhdrVO> findAllPutawayHdr(String finYr, String branchCode, String client) {
        List<MWMSPutawayhdrVO> wmsPutawayhdrVO = new ArrayList<>();
        try {
//            wmsPutawayhdrVO = wmsPutawayhdrRepo.findAllPutawayHdrDetails(finYr, branchCode, client);
            wmsPutawayhdrVO = mwmsPutawayhdrRepo.findAll();
        } catch (Exception e) {
            LOGGER.error("Error fetching putaway headers: {}", e.getMessage(), e);
        }
        return wmsPutawayhdrVO;
    }

    @Override
    public MWMSPutawayhdrVO getPutawayHdrById(long id) {
        return mwmsPutawayhdrRepo.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Map<String, Object> createUpdatePutawayHdr(MWMSPutawayhdrDTO putawayhdrDTO) throws ApplicationException {
        Map<String, Object> response = new HashMap<>();
        
        try {
            MWMSPutawayhdrVO putawayhdrVO;
            boolean isNew = ObjectUtils.isEmpty(putawayhdrDTO.getId());
            
            if (!isNew) {
                // Update existing record
                LOGGER.info("Updating existing PutawayHdr with ID: {}", putawayhdrDTO.getId());
                Optional<MWMSPutawayhdrVO> existingHdr = mwmsPutawayhdrRepo.findById(putawayhdrDTO.getId());
                if (!existingHdr.isPresent()) {
                    throw new ApplicationException("PutawayHdr not found with ID: " + putawayhdrDTO.getId());
                }
                putawayhdrVO = existingHdr.get();
                
                // Delete existing details
                mwmsPutawaydtlRepo.findBywtPutawayhdr(putawayhdrVO);
            } else {
                // Create new record
                LOGGER.info("Creating new PutawayHdr");
                putawayhdrVO = new MWMSPutawayhdrVO();
                
                // Generate docId if not provided
                if (ObjectUtils.isEmpty(putawayhdrDTO.getDocId())) {
                    String generatedDocId = "PA" + System.currentTimeMillis();
                    putawayhdrVO.setDocId(generatedDocId);
                } else {
                    putawayhdrVO.setDocId(putawayhdrDTO.getDocId());
                }
            }
            
            // Populate header fields
            populateHeaderFields(putawayhdrDTO, putawayhdrVO);
            
            // Process details
            List<MWMSPutawaydtlVO> details = processDetails(putawayhdrDTO, putawayhdrVO);
            putawayhdrVO.setMwmsPutawaydtlList(details);
            
            // Calculate totals
            calculateTotals(putawayhdrVO);
            
            // Save the main entity
            MWMSPutawayhdrVO savedPutawayHdr = mwmsPutawayhdrRepo.save(putawayhdrVO);
            
            // Set back reference and save details
            for (MWMSPutawaydtlVO detail : details) {
                detail.setWtPutawayhdr(savedPutawayHdr);
                detail.setWtPutawayhdrId(savedPutawayHdr.getId());
            }
            mwmsPutawaydtlRepo.saveAll(details);
            
            response.put("success", true);
            response.put("message", isNew ? "PutawayHdr created successfully" : "PutawayHdr updated successfully");
            response.put("data", savedPutawayHdr);
            
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error saving PutawayHdr: {}", e.getMessage(), e);
            throw new ApplicationException("Failed to save PutawayHdr: " + e.getMessage());
        }
        
        return response;
    }

    private void populateHeaderFields(MWMSPutawayhdrDTO dto, MWMSPutawayhdrVO vo) {
        vo.setCancel(dto.getCancel());
        vo.setSourceId(dto.getSourceId());
        vo.setMapName(dto.getMapName());
        vo.setUserName(dto.getUserName());
        vo.setModifiedOn(dto.getModifiedOn());
        vo.setCreatedBy(dto.getCreatedBy());
        vo.setCreatedOn(dto.getCreatedOn());
        vo.setWkId(dto.getWkId());
        vo.setAppLevel(dto.getAppLevel());
        vo.setAppDesc(dto.getAppDesc());
        vo.setAppSLevel(dto.getAppSLevel());
        vo.setCancelRemarks(dto.getCancelRemarks());
        vo.setWfRoles(dto.getWfRoles());
        vo.setRecId(dto.getRecId());
        vo.setApproval(dto.getApproval());
        vo.setFinYr(dto.getFinYr());
        vo.setBranch(dto.getBranch());
        vo.setBranchCode(dto.getBranchCode());
        vo.setBranchId(dto.getBranchId());
        vo.setDocTypeCode(dto.getDocTypeCode());
        vo.setPrefix(dto.getPrefix());
        vo.setDocDate(dto.getDocDate());
        vo.setEntryNo(dto.getEntryNo());
        vo.setEntryDate(dto.getEntryDate());
        vo.setShortName(dto.getShortName());
        vo.setSupplier(dto.getSupplier());
        vo.setSupplierType(dto.getSupplierType());
        vo.setCarrier(dto.getCarrier());
        vo.setModeOfShipment(dto.getModeOfShipment());
        vo.setVehicleType(dto.getVehicleType());
        vo.setVehicleNo(dto.getVehicleNo());
        vo.setDriverName(dto.getDriverName());
        vo.setContact(dto.getContact());
        vo.setGoodsDesc(dto.getGoodsDesc());
        vo.setInTime(dto.getInTime());
        vo.setOutTime(dto.getOutTime());
        vo.setSecurityPersonName(dto.getSecurityPersonName());
        vo.setGrnDate(dto.getGrnDate());
        vo.setGrnFlag(dto.getGrnFlag());
        vo.setType(dto.getType());
        vo.setTransId(dto.getTransId());
        vo.setSourceScreen(dto.getSourceScreen());
        vo.setSubTypeCode(dto.getSubTypeCode());
        vo.setCustomer(dto.getCustomer());
        vo.setClient(dto.getClient());
        vo.setWarehouse(dto.getWarehouse());
        vo.setRefNo(dto.getRefNo());
        vo.setRefDate(dto.getRefDate());
        vo.setCore(dto.getCore());
        vo.setClientType(dto.getClientType());
        vo.setPaRule(dto.getPaRule());
        vo.setLType(dto.getLType());
        vo.setRowControl(dto.getRowControl());
        vo.setLevelControl(dto.getLevelControl());
        vo.setPalletPick(dto.getPalletPick());
        vo.setLocationClass(dto.getLocationClass());
        vo.setStockDate(dto.getStockDate());
        vo.setGrnNo(dto.getGrnNo());
        vo.setWStatus(dto.getWStatus());
        vo.setStatusCtrl(dto.getStatusCtrl());
        vo.setSTransId(dto.getSTransId());
        vo.setFifoFlag(dto.getFifoFlag());
        vo.setFinYrEndt(dto.getFinYrEndt());
        vo.setLotNo(dto.getLotNo());
        vo.setPFlag(dto.getPFlag());
        vo.setEnteredBy(dto.getEnteredBy());
        vo.setDataLoad(dto.getDataLoad());
        vo.setIdocno(dto.getIdocno());    }

    private List<MWMSPutawaydtlVO> processDetails(MWMSPutawayhdrDTO dto, MWMSPutawayhdrVO vo) throws ApplicationException {
        List<MWMSPutawaydtlVO> details = new ArrayList<>();
        if (ObjectUtils.isNotEmpty(dto.getPutawayDtlDTOs())) {
            for (MWMSPutawaydtlDTO detailDTO : dto.getPutawayDtlDTOs()) {
                MWMSPutawaydtlVO detailVO = new MWMSPutawaydtlVO();
                
                // Map detail fields
                detailVO.setWtGrnAmendmentHdrId(detailDTO.getWtGrnAmendmentHdrId());
                detailVO.setLrHawbHblNo(detailDTO.getLrHawbHblNo());
                detailVO.setIndcNo(detailDTO.getIndcNo());
                detailVO.setItemType(detailDTO.getItemType());
                detailVO.setPartNo(detailDTO.getPartNo());
                detailVO.setPartDesc(detailDTO.getPartDesc());
                detailVO.setWeight(detailDTO.getWeight());
                detailVO.setRemarks(detailDTO.getRemarks());
                detailVO.setLocationType(detailDTO.getLocationType());
                detailVO.setRowNo(detailDTO.getRowNo());
                detailVO.setBay(detailDTO.getBay());
                detailVO.setLevelNo(detailDTO.getLevelNo());
                detailVO.setPalletNo(detailDTO.getPalletNo());
                detailVO.setRate(detailDTO.getRate());
                detailVO.setAmount(detailDTO.getAmount());
                detailVO.setPRate(detailDTO.getPRate());
                detailVO.setPAmount(detailDTO.getPAmount());
                detailVO.setWtPutawaydtlRow(detailDTO.getWtPutawaydtlRow());
                detailVO.setSQty(detailDTO.getSQty());
                detailVO.setSsQty(detailDTO.getSsQty());
                detailVO.setSku(detailDTO.getSku());
                detailVO.setSSku(detailDTO.getSSku());
                detailVO.setInvQty(detailDTO.getInvQty());
                detailVO.setRecQty(detailDTO.getRecQty());
                detailVO.setShortQty(detailDTO.getShortQty());
                detailVO.setDamageQty(detailDTO.getDamageQty());
                detailVO.setSssQty(detailDTO.getSssQty());
                detailVO.setQcFlag(detailDTO.getQcFlag());
                detailVO.setNoOfPallet(detailDTO.getNoOfPallet());
                detailVO.setSuQty(detailDTO.getSuQty());
                detailVO.setRpQty(detailDTO.getRpQty());
                detailVO.setSrpQty(detailDTO.getSrpQty());
                detailVO.setPalletCount(detailDTO.getPalletCount());
                detailVO.setPalletQty(detailDTO.getPalletQty());
                detailVO.setDefectiveQcFlag(detailDTO.getDefectiveQcFlag());
                detailVO.setBkPalletQty(detailDTO.getBkPalletQty());
                detailVO.setGrnQty(detailDTO.getGrnQty());
                detailVO.setPlFlag(detailDTO.getPlFlag());
                detailVO.setHqcFlag(detailDTO.getHqcFlag());
                detailVO.setPGroup(detailDTO.getPGroup());
                detailVO.setBatchNo(detailDTO.getBatchNo());
                detailVO.setBatchDt(detailDTO.getBatchDt());
                detailVO.setTPartNo(detailDTO.getTPartNo());
                detailVO.setExpDate(detailDTO.getExpDate());
                detailVO.setQrPartNo(detailDTO.getQrPartNo());
                detailVO.setVerified(detailDTO.getVerified());
                detailVO.setQrPallet(detailDTO.getQrPallet());
                detailVO.setQrpPartNo(detailDTO.getQrpPartNo());
                detailVO.setDStatus(detailDTO.getDStatus());
                detailVO.setVFlg(detailDTO.getVFlg());
                detailVO.setBatchStatus(detailDTO.getBatchStatus());
                detailVO.setSloc(detailDTO.getSloc());
                
                details.add(detailVO);
            }
        }
        
        return details;
    }

    private void calculateTotals(MWMSPutawayhdrVO vo) {
        long totalGrnQty = 0;
        long totalPutawayQty = 0;
        long totalRecQty = 0;
        
        if (ObjectUtils.isNotEmpty(vo.getMwmsPutawaydtlList())) {
            for (MWMSPutawaydtlVO detail : vo.getMwmsPutawaydtlList()) {
                totalGrnQty += ObjectUtils.defaultIfNull(detail.getGrnQty(), 0L);
                totalPutawayQty += ObjectUtils.defaultIfNull(detail.getInvQty(), 0L);
                totalRecQty += ObjectUtils.defaultIfNull(detail.getRecQty(), 0L);
            }
        }
        
        vo.setTotGrnQty(totalGrnQty);
        vo.setTotPutawayQty(totalPutawayQty);
        vo.setTotRecQty(totalRecQty);
    }


//    @Override
//    public Map<String, Object> updatePutawayQcStatus(Long putawayHdrId, List<Long> putawayDtlIds) throws ApplicationException {
//        WMSPutawayhdrVO wmsPutawayhdrVO = wmsPutawayhdrRepo.findById(putawayHdrId).orElse(null);
//        if (wmsPutawayhdrVO == null) {
//            throw new ApplicationException("PutawayHdr not found with ID: " + putawayHdrId);
//        }
//        
//        List<WMSPutawaydtlVO> wmsPutawaydtlVOs = wmsPutawaydtlRepo.findByWtPutawayhdrId(putawayHdrId);
//        for (Long id : putawayDtlIds) {
//            WMSPutawaydtlVO putawaydtlVO = wmsPutawaydtlRepo.findById(id).orElse(null);
//            if (putawaydtlVO != null) {
//                putawaydtlVO.setQcFlag("T"); // Set QC flag to "T" for tested/approved
//                wmsPutawaydtlVOs.add(putawaydtlVO);
//            }
//        }
        
//        wmsPutawayhdrVO.setWtPutawaydtlList(wmsPutawaydtlVOs);
//        wmsPutawayhdrRepo.save(wmsPutawayhdrVO);	
//        
//        WMSPutawayhdrVO updatedPutawayHdr = wmsPutawayhdrRepo.findById(putawayHdrId).orElse(null);
//        
//        Map<String, Object> response = new HashMap<>();
//        response.put("wmsPutawayhdrVO", updatedPutawayHdr);
//        return response;
//    }

	
}