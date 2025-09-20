package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uniworld.wms.entity.UserLoginClientAccessVO;
import com.uniworld.wms.entity.UserVO;

public interface UserClientAccessRepo extends JpaRepository<UserLoginClientAccessVO,Long> {

	List<UserLoginClientAccessVO> findByUserVO(UserVO userVO);

	

//	Set<Object[]> findCustomerByOrgIdAndBranchCode(Long orgid, String branchcode);

//	Set<Object[]> findClientByOrgIdAndCustomer(Long orgid, String customer);

}
