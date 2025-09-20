package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.WMSPutawaydtlVO;
import com.uniworld.wms.entity.WMSPutawayhdrVO;

@Repository
public interface WMSPutawaydtlRepo extends JpaRepository<WMSPutawaydtlVO, Long> {

    // Find all details by header
    List<WMSPutawaydtlVO> findByWtPutawayhdr(WMSPutawayhdrVO wtPutawayhdr);
    
    // Find details by header ID
    List<WMSPutawaydtlVO> findByWtPutawayhdrId(Long wtPutawayhdrId);
    
    // Find by part number
    List<WMSPutawaydtlVO> findByPartNo(String partNo);
    
    // Find by batch number
    List<WMSPutawaydtlVO> findByBatchNo(String batchNo);
    
    // Find by SKU
    List<WMSPutawaydtlVO> findBySku(String sku);
    
    // Find by quality control flag
    List<WMSPutawaydtlVO> findByQcFlag(String qcFlag);
    
    // Find details with pending putaway quantity (where putaway not completed)
    @Query("SELECT d FROM WMSPutawaydtlVO d WHERE d.wtPutawayhdrId = :headerId AND d.recQty > d.invQty")
    List<WMSPutawaydtlVO> findPendingPutawayItems(@Param("headerId") Long headerId);
    
    // Find by pallet number
    List<WMSPutawaydtlVO> findByPalletNo(String palletNo);
    
    // Find by location details
    @Query("SELECT d FROM WMSPutawaydtlVO d WHERE d.rowNo = :rowNo AND d.bay = :bay AND d.levelNo = :levelNo")
    List<WMSPutawaydtlVO> findByLocation(
        @Param("rowNo") String rowNo,
        @Param("bay") String bay,
        @Param("levelNo") String levelNo);
    
    // Native query to find items needing QC verification
    @Query(nativeQuery = true, value = "SELECT d.* FROM wt_putawaydtl d WHERE d.wt_putawayhdrid = :headerId AND (d.qcflag IS NULL OR d.qcflag = 'N')")
    List<WMSPutawaydtlVO> findItemsNeedingQC(@Param("headerId") Long headerId);
}