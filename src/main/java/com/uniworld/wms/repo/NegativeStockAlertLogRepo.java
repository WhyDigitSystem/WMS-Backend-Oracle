package com.uniworld.wms.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.NegativeStockAlertLogVO;

@Repository
public interface NegativeStockAlertLogRepo extends JpaRepository<NegativeStockAlertLogVO, Long> {
    
    @Query("SELECT l FROM NegativeStockAlertLogVO l WHERE " +
           "l.alertDate = :alertDate AND " +
           "l.app = :app AND " +
           "l.branchcode = :branchcode AND " +
           "l.client = :client AND " +
           "l.partno = :partno AND " +
           "l.batchno = :batchno AND " +
           "l.grnno = :grnno AND " +
           "(l.pallet = :pallet OR (l.pallet IS NULL AND :pallet IS NULL))")
    Optional<NegativeStockAlertLogVO> findByUniqueKey(
            @Param("alertDate") LocalDate alertDate,
            @Param("app") String app,
            @Param("branchcode") String branchcode,
            @Param("client") String client,
            @Param("partno") String partno,
            @Param("batchno") String batchno,
            @Param("grnno") String grnno,
            @Param("pallet") String pallet);
    
    @Query("SELECT l FROM NegativeStockAlertLogVO l WHERE " +
           "l.alertDate = :alertDate AND " +
           "l.alertSentFlag = :alertSentFlag")
    List<NegativeStockAlertLogVO> findByAlertDateAndFlag(
            @Param("alertDate") LocalDate alertDate,
            @Param("alertSentFlag") Character alertSentFlag);
    
    @Query("SELECT l FROM NegativeStockAlertLogVO l WHERE " +
           "l.alertDate = :alertDate AND " +
           "l.alertSentFlag = 'T'")
    List<NegativeStockAlertLogVO> findSentAlertsForDate(@Param("alertDate") LocalDate alertDate);
}