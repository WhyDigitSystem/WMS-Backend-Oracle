package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.ReversePickDetailsVO;
import com.uniworld.wms.entity.ReversePickVO;

@Repository
public interface ReversePickDetailsRepo extends JpaRepository<ReversePickDetailsVO, Long>{

	List<ReversePickDetailsVO> findByReversePickVO(ReversePickVO reversePickVO);


}
