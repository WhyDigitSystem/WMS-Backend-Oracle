
package com.uniworld.wms.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.MWMSPutawayhdrVO;

@Repository
public interface MWMSPutawayhdrRepo extends JpaRepository<MWMSPutawayhdrVO, Long> {
    
    // Custom method using query method naming convention
    List<MWMSPutawayhdrVO> findByFinYrAndBranchCodeAndClientOrderByDocDateDesc(
        String finYr, String branchCode, String client);
  
    
    // Native query for today's records
    @Query(nativeQuery = true, value = "SELECT w.* FROM mwms_putawayhdr w WHERE w.finyr = ?1 AND w.branchcode = ?2 AND w.client = ?3 AND TO_DATE(w.createdon) = TO_DATE(SYSDATE) ORDER BY w.docdate DESC")
	List<MWMSPutawayhdrVO> findAllPutawayHdrDetails(String finYr, String branchCode, String client);
}