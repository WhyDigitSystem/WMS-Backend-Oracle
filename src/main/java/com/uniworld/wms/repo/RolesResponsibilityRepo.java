package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uniworld.wms.entity.RolesResponsibilityVO;
import com.uniworld.wms.entity.RolesVO;

public interface RolesResponsibilityRepo extends JpaRepository<RolesResponsibilityVO, Long>{

	List<RolesResponsibilityVO> findByRolesVO(RolesVO rolesVO);

}
