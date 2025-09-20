package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uniworld.wms.entity.SalesReturnDetailsVO;
import com.uniworld.wms.entity.SalesReturnVO;

public interface SalesReturnDetailsRepo extends JpaRepository<SalesReturnDetailsVO, Long> {

	List<SalesReturnDetailsVO> findBySalesReturnVO(SalesReturnVO salesReturnVO);

}
