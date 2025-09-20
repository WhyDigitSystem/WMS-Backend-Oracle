package com.uniworld.wms.service;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.uniworld.wms.dto.ChangePasswordFormDTO;
import com.uniworld.wms.dto.LoginFormDTO;
import com.uniworld.wms.dto.RefreshTokenDTO;
import com.uniworld.wms.dto.ResetPasswordFormDTO;
import com.uniworld.wms.dto.ResponsibilityDTO;
import com.uniworld.wms.dto.RolesDTO;
import com.uniworld.wms.dto.SignUpFormDTO;
import com.uniworld.wms.dto.UserResponseDTO;
import com.uniworld.wms.entity.ResponsibilityVO;
import com.uniworld.wms.entity.RolesVO;
import com.uniworld.wms.entity.UserVO;
import com.uniworld.wms.exception.ApplicationException;

@Service
public interface AuthService {

	public void signup(SignUpFormDTO signUpRequest);

	public UserResponseDTO login(LoginFormDTO loginRequest,HttpServletRequest httpRequest) throws ApplicationException;

	public void logout(String userName);

	public void changePassword(ChangePasswordFormDTO changePasswordRequest);

	public void resetPassword(ResetPasswordFormDTO resetPasswordRequest);

	public RefreshTokenDTO getRefreshToken(String userName, String tokenId) throws ApplicationException;
	
	List<Map<String, Object>> getResponsibilityForRolesByOrgId(Long orgId);
	
	Map<String, Object> createUpdateRoles(RolesDTO rolesDTO) throws ApplicationException;
	
	public List<RolesVO> getAllRoles(Long orgId);

	public List<RolesVO> getAllActiveRoles(Long orgId);
	
	RolesVO getRolesById(Long id) throws ApplicationException;
	
	Map<String, Object> createUpdateResponsibilities(ResponsibilityDTO responsibilityDTO) throws ApplicationException;
	
	public List<ResponsibilityVO> getAllResponsibility(Long orgId);

	public List<ResponsibilityVO> getAllActiveResponsibility(Long orgId);
	
	ResponsibilityVO getResponsibilityById(Long id) throws ApplicationException;
	
	List<UserVO>getAllUsersByOrgId(Long orgId);
	
	public UserVO getUserById(Long userId);

	public UserVO getUserByUserName(String userName);

	

}
