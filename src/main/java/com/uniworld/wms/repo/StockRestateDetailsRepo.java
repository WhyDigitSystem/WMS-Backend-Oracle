package com.uniworld.wms.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.StockRestateDetailsVO;

@Repository
public interface StockRestateDetailsRepo extends JpaRepository<StockRestateDetailsVO, Long>{

}
