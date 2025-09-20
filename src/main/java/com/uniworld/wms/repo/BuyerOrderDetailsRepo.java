package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.BuyerOrderDetailsVO;
import com.uniworld.wms.entity.BuyerOrderVO;
@Repository
public interface BuyerOrderDetailsRepo extends JpaRepository<BuyerOrderDetailsVO, Long>{

	List<BuyerOrderDetailsVO> findByBuyerOrderVO(BuyerOrderVO buyerOrderVO);

}
