
package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.MWMSPutawaydtlVO;
import com.uniworld.wms.entity.MWMSPutawayhdrVO;


@Repository
public interface MWMSPutawaydtlRepo extends JpaRepository<MWMSPutawaydtlVO, Long> {

    // Find all details by header
	 List<MWMSPutawaydtlVO> findBywtPutawayhdr(MWMSPutawayhdrVO putawayhdrVO);
    
    // Find details by header ID
    
    // Find by part number
    List<MWMSPutawaydtlVO> findByPartNo(String partNo);
    
    // Find by batch number
    List<MWMSPutawaydtlVO> findByBatchNo(String batchNo);
    
    // Find by SKU
    List<MWMSPutawaydtlVO> findBySku(String sku);
    
    // Find by quality control flag
    List<MWMSPutawaydtlVO> findByQcFlag(String qcFlag);
    
    // Find details with pending putaway quantity (where putaway not completed)
    @Query(nativeQuery = true, value = "SELECT d.* FROM mwms_putawaydtl d WHERE d.wt_putawayhdrid = :headerId AND d.recqty > d.invqty")
    List<MWMSPutawaydtlVO> findPendingPutawayItems(@Param("headerId") Long headerId);
    
    // Find by pallet number
    List<MWMSPutawaydtlVO> findByPalletNo(String palletNo);
    
    // Find by location details
    @Query("SELECT d FROM MWMSPutawaydtlVO d WHERE d.rowNo = :rowNo AND d.bay = :bay AND d.levelNo = :levelNo")
    List<MWMSPutawaydtlVO> findByLocation(
        @Param("rowNo") String rowNo,
        @Param("bay") String bay,
        @Param("levelNo") String levelNo);
    
    // Native query to find items needing QC verification
    @Query(nativeQuery = true, value = "SELECT d.* FROM mwms_putawaydtl d WHERE d.wt_putawayhdrid = :headerId AND (d.qcflag IS NULL OR d.qcflag = 'N')")
    List<MWMSPutawaydtlVO> findItemsNeedingQC(@Param("headerId") Long headerId);
}