package com.wfd.dot1.cwfm.service;



import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.wfd.dot1.cwfm.dao.DashboardDao;
import com.wfd.dot1.cwfm.dto.DashboardDTO;
import com.wfd.dot1.cwfm.dto.WorkOrderDTO;
import com.wfd.dot1.cwfm.pojo.MasterUser;
import com.wfd.dot1.cwfm.pojo.PersonOrgLevel;
@Service
public class DashboardServiceImpl implements DashboardService{

	@Autowired
	DashboardDao dao;
	
	@Autowired
	CommonService commonService;
	
	@Override
	public int getGatePassListingDetails(String unitId, String deptId, String gatePassTypeId, String type
			) {
		// TODO Auto-generated method stub
		return dao.getGatePassListingDetails(unitId,deptId,gatePassTypeId,type);
	}
	@Override
	public int getGatePassActionListingDetails(String unitId, String deptId, String gatePassTypeId
			) {
		// TODO Auto-generated method stub
		return dao.getGatePassActionListingDetails( unitId,  deptId,  gatePassTypeId
				 );
	}

	@Override
	public int getGatePassListingForApprovers(String unitId ,String deptId,MasterUser user,String gatePassTypeId,String type) {
		int workFlowTypeId = dao.getWorkFlowTYpeNew(unitId,gatePassTypeId);
			return dao.getGatePassListingForApprovers(user.getRoleId(),workFlowTypeId,gatePassTypeId,deptId,unitId,type);
	}
	
	@Override
	public int getGatePassActionListingForApprovers(String unitId ,String deptId,MasterUser user,String gatePassTypeId) {
		int workFlowTypeId = dao.getWorkFlowTYpeNew(unitId,gatePassTypeId);
			return dao.getGatePassActionListingForApprovers(user.getRoleId(),workFlowTypeId,gatePassTypeId,deptId,unitId);
	}
	
	@Override
	 public DashboardDTO getDashboard(MasterUser user) {

		List<PersonOrgLevel> orgLevel = commonService.getPersonOrgLevelDetails(user.getUserAccount());
    	Map<String,List<PersonOrgLevel>> groupedByLevelDef = orgLevel.stream()
    			.collect(Collectors.groupingBy(PersonOrgLevel::getLevelDef));
    	List<PersonOrgLevel> contList = groupedByLevelDef.getOrDefault("Contractor", new ArrayList<>());
    	
    	List<PersonOrgLevel> peList = groupedByLevelDef.getOrDefault("Principal Employer", new ArrayList<>());
    	String userId = String.valueOf(user.getUserId());
	        DashboardDTO dto = new DashboardDTO();

	        dto.setActiveWorkmen(dao.getActiveWorkmen(userId));
	        dto.setActiveWO(dao.getActiveWorkOrderCount(contList));
	        dto.setActiveLL(dao.getActiveLicenseCount(contList, "LL"));
	        dto.setActiveWC(dao.getActiveLicenseCount(contList, "WC"));
	        dto.setActiveESIC(dao.getActiveLicenseCount(contList, "ESIC"));
	        dto.setPlantWorkmenList(dao.getPlantWorkmen(peList));
	        dto.setPlantContrWorkmenList(dao.getPlanContractortWorkmen(peList));
	        dto.setExpiryList(dao.getExpiryList(contList));
	        dto.setActiveWOList(dao.getActiveWO(contList));

	        return dto;
	    }
	@Override
	public List<WorkOrderDTO> getWorkmenByWO(long woId,String contractorId) {
		// TODO Auto-generated method stub
		return dao.getWorkmenByWO(woId,contractorId);
	}
}
