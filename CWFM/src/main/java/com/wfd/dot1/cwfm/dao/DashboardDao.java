package com.wfd.dot1.cwfm.dao;

import java.util.List;

import com.wfd.dot1.cwfm.dto.ExpiryDTO;
import com.wfd.dot1.cwfm.dto.PlantWorkmenDTO;
import com.wfd.dot1.cwfm.dto.WorkOrderDTO;
import com.wfd.dot1.cwfm.pojo.PersonOrgLevel;

public interface DashboardDao {

	
	int getGatePassListingDetails(String unitId, String deptId, String gatePassTypeId, String type);

	int getGatePassActionListingDetails(String unitId, String deptId, String gatePassTypeId);

	int getWorkFlowTYpeNew(String principalEmployer, String gatePassAction);

	int getGatePassListingForApprovers(String roleId, int workFlowType, String gatePassTypeId, String deptId,
			String unitId, String type);

	int getGatePassActionListingForApprovers(String roleId, int workFlowType, String gatePassTypeId, String deptId,
			String unitId);

	int getWorkFlowTypeId(String unitId, String actionId);

	List<WorkOrderDTO> getActiveWO(List<PersonOrgLevel> contList);

	List<ExpiryDTO> getExpiryList(List<PersonOrgLevel> contList);


	int getActiveWorkmen(String userId);

	int getActiveWorkOrderCount(List<PersonOrgLevel> contList);

	int getActiveLicenseCount(List<PersonOrgLevel> contList, String licenseType);

	List<PlantWorkmenDTO> getPlantWorkmen(List<PersonOrgLevel> peList);

	List<PlantWorkmenDTO> getPlanContractortWorkmen(List<PersonOrgLevel> peList);

	List<WorkOrderDTO> getWorkmenByWO(long woId, String contractorId);

}
