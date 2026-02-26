package com.uniworld.wms.controller;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.uniworld.wms.entity.MWMSPutawayhdrVO;
import com.uniworld.wms.service.MWMSPutawayhdrService;


@CrossOrigin
@RestController
@RequestMapping("/api/mwmsputaway")
public class MWMSPutawayController {

    public static final Logger LOGGER = LoggerFactory.getLogger(WMSPutawayController.class);
    
    @Autowired
    MWMSPutawayhdrService mwmsPutawayService;

    @GetMapping("/findAllPutaway")
    public ResponseEntity<?> findAllPutawayHdr(@RequestParam String finYr, @RequestParam String branchCode,
            @RequestParam String client) {
        try {
            List<MWMSPutawayhdrVO> putawayHdrs = new ArrayList<>();
            putawayHdrs = mwmsPutawayService.findAllPutawayHdr(finYr, branchCode, client);
            return ResponseEntity.ok(putawayHdrs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching putaway headers");
        }
    }
    
    // Alternative implementation with ResponseDTO (commented out)
//    @GetMapping("/findAllPutaway")
//    public ResponseEntity<ResponseDTO> findAllPutawayHdr(@RequestParam String finYr, @RequestParam String branchCode,
//            @RequestParam String client) {
//        String methodName = "findAllPutawayHdr()";
//        LOGGER.debug(CommonConstant.STARTING_METHOD, methodName);
//        String errorMsg = null;
//        Map<String, Object> responseObjectsMap = new HashMap<>();
//        ResponseDTO responseDTO = null;
//        List<WMSPutawayhdrVO> putawayHdrs = new ArrayList<>();
//        try {
//            putawayHdrs = wmsPutawayService.findAllPutawayHdr(finYr, branchCode, client);
//        } catch (Exception e) {
//            errorMsg = e.getMessage();
//            LOGGER.error(UserConstants.ERROR_MSG_METHOD_NAME, methodName, errorMsg);
//        }
//        if (StringUtils.isBlank(errorMsg)) {
//            responseObjectsMap.put(CommonConstant.STRING_MESSAGE,
//                    "Putaway headers information get successfully");
//            responseObjectsMap.put("putawayHdrs", putawayHdrs);
//            responseDTO = createServiceResponse(responseObjectsMap);
//        } else {
//            responseDTO = createServiceResponseError(responseObjectsMap,
//                    "Putaway headers information receive failed", errorMsg);
//        }
//        LOGGER.debug(CommonConstant.ENDING_METHOD, methodName);
//        return ResponseEntity.ok().body(responseDTO);
//    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPutawayHdrById(@PathVariable Long id) {
        try {
            MWMSPutawayhdrVO putawayHdr = mwmsPutawayService.getPutawayHdrById(id);
            if (putawayHdr != null) {
                return ResponseEntity.ok(putawayHdr);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Putaway header not found with ID: " + id);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching putaway header");
        }
    }
    
    // Alternative implementation with ResponseDTO (commented out)
//    @GetMapping("/{id}")
//    public ResponseEntity<ResponseDTO> getPutawayHdrById(@PathVariable Long id) {
//        String methodName = "getPutawayHdrById()";
//        LOGGER.debug(CommonConstant.STARTING_METHOD, methodName);
//        String errorMsg = null;
//        Map<String, Object> responseObjectsMap = new HashMap<>();
//        ResponseDTO responseDTO = null;
//        WMSPutawayhdrVO putawayHdr = null;
//        try {
//            putawayHdr = wmsPutawayService.getPutawayHdrById(id);
//        } catch (Exception e) {
//            errorMsg = e.getMessage();
//            LOGGER.error(UserConstants.ERROR_MSG_METHOD_NAME, methodName, errorMsg);
//        }
//        if (StringUtils.isBlank(errorMsg)) {
//            responseObjectsMap.put(CommonConstant.STRING_MESSAGE,
//                    "Putaway header information get successfully");
//            responseObjectsMap.put("putawayHdr", putawayHdr);
//            responseDTO = createServiceResponse(responseObjectsMap);
//        } else {
//            responseDTO = createServiceResponseError(responseObjectsMap,
//                    "Putaway header information receive failed", errorMsg);
//        }
//        LOGGER.debug(CommonConstant.ENDING_METHOD, methodName);
//        return ResponseEntity.ok().body(responseDTO);
//    }

//    @PutMapping("/updatePutawayQc")
//    public ResponseEntity<ResponseDTO> updatePutawayQcStatus(@RequestParam Long putawayHdrId, @RequestParam List<Long> putawayDtlIds) {
//        String methodName = "updatePutawayQcStatus()";
//        LOGGER.debug(CommonConstant.STARTING_METHOD, methodName);
//        String errorMsg = null;
//        Map<String, Object> responseObjectsMap = new HashMap<>();
//        ResponseDTO responseDTO = null;
//        try {
//            Map<String, Object> result = wmsPutawayService.updatePutawayQcStatus(putawayHdrId, putawayDtlIds);
//            responseObjectsMap.put(CommonConstant.STRING_MESSAGE, "QC Status Updated Successfully");
//            responseObjectsMap.put("wmsPutawayhdrVO", result.get("wmsPutawayhdrVO"));
//            responseDTO = createServiceResponse(responseObjectsMap);
//        } catch (Exception e) {
//            errorMsg = e.getMessage();
//            LOGGER.error(UserConstants.ERROR_MSG_METHOD_NAME, methodName, errorMsg);
//            responseDTO = createServiceResponseError(responseObjectsMap, "Failed to update QC status", errorMsg);
//        }
//        LOGGER.debug(CommonConstant.ENDING_METHOD, methodName);
//        return ResponseEntity.ok().body(responseDTO);
//    }

    // Additional endpoints for create/update operations (commented out)
//    @PostMapping
//    public ResponseEntity<?> createPutawayHdr(@RequestBody WMSPutawayhdrDTO putawayhdrDTO) {
//        try {
//            Map<String, Object> response = wmsPutawayService.createUpdatePutawayHdr(putawayhdrDTO);
//            return ResponseEntity.status(HttpStatus.CREATED).body(response);
//        } catch (ApplicationException e) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creating putaway header");
//        }
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<?> updatePutawayHdr(@PathVariable Long id, @RequestBody WMSPutawayhdrDTO putawayhdrDTO) {
//        try {
//            putawayhdrDTO.setId(id);
//            Map<String, Object> response = wmsPutawayService.createUpdatePutawayHdr(putawayhdrDTO);
//            return ResponseEntity.ok(response);
//        } catch (ApplicationException e) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating putaway header");
//        }
//    }

    // Helper methods for ResponseDTO (same as your existing methods)
//    private ResponseDTO createServiceResponseError(Map<String, Object> responseObjectsMap, String errorMsg,
//            String errorMsg2) {
//        // TODO: Implement your ResponseDTO error creation logic
//        ResponseDTO responseDTO = new ResponseDTO();
//        responseDTO.setStatus("ERROR");
//        responseDTO.setMessage(errorMsg);
//        responseDTO.setData(responseObjectsMap);
//        return responseDTO;
//    }
//
//    private ResponseDTO createServiceResponse(Map<String, Object> responseObjectsMap) {
//        // TODO: Implement your ResponseDTO success creation logic
//        ResponseDTO responseDTO = new ResponseDTO();
//        responseDTO.setStatus("SUCCESS");
//        responseDTO.setMessage("Operation completed successfully");
//        responseDTO.setData(responseObjectsMap);
//        return responseDTO;
//    }
}