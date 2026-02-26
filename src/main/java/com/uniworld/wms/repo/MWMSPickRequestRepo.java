package com.uniworld.wms.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.MWMSPickRequesthdrVO;
import com.uniworld.wms.entity.WMSPickRequestVO;

@Repository
public interface MWMSPickRequestRepo extends JpaRepository<MWMSPickRequesthdrVO, Long> {
    
    // Custom method using query method naming convention
    List<WMSPickRequestVO> findByFinYearAndBranchCodeAndClientOrderByDocDateDesc(
        String finYear, String branchCode, String client);
    
    // OR using @Query annotation with JPQL
    @Query(nativeQuery = true,value="SELECT w.* FROM mwms_pickrequesthdr w WHERE w.finyear =?1 AND w.branchcode =?2 AND w.client =?3 and to_date(createdon) = to_date('04-Nov-2025') ORDER BY w.docDate DESC")
    List<MWMSPickRequesthdrVO> findAllPickRequestDetails( String finYear,String branchCode, String client);
    
    // OR using native SQL query
//    @Query(value = "SELECT * FROM wt_pickrequesthdr WHERE finyear = :finYear AND branchcode = :branchCode AND client = :client ORDER BY docdate DESC", 
//           nativeQuery = true)
//    List<WMSPickRequestVO> findAllPickRequestNative(
//        @Param("finYear") String finYear,
//        @Param("branchCode") String branchCode,
//        @Param("client") String client);
}