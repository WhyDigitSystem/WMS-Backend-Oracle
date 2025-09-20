package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uniworld.wms.entity.ResponsibilityVO;
import com.uniworld.wms.entity.ScreensVO;

public interface ScreensRepo extends JpaRepository<ScreensVO, Long>{

	List<ScreensVO> findByResponsibilityVO(ResponsibilityVO responsibilityVO);

}
