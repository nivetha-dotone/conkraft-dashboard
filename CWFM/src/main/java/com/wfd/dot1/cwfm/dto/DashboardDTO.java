package com.wfd.dot1.cwfm.dto;

import java.util.List;

public class DashboardDTO {

    private int activeWorkmen;
    private int activeWO;
    private int activeLL;
    private int activeWC;
    private int activeESIC;

    private List<PlantWorkmenDTO> plantWorkmenList;
    private List<PlantWorkmenDTO> plantContrWorkmenList;
    
    public List<PlantWorkmenDTO> getPlantContrWorkmenList() {
		return plantContrWorkmenList;
	}
	public void setPlantContrWorkmenList(List<PlantWorkmenDTO> plantContrWorkmenList) {
		this.plantContrWorkmenList = plantContrWorkmenList;
	}
	private List<ExpiryDTO> expiryList;
    private List<WorkOrderDTO> activeWOList;
	public int getActiveWorkmen() {
		return activeWorkmen;
	}
	public void setActiveWorkmen(int activeWorkmen) {
		this.activeWorkmen = activeWorkmen;
	}
	
	public int getActiveWO() {
		return activeWO;
	}
	public void setActiveWO(int activeWO) {
		this.activeWO = activeWO;
	}
	public int getActiveLL() {
		return activeLL;
	}
	public void setActiveLL(int activeLL) {
		this.activeLL = activeLL;
	}
	public int getActiveWC() {
		return activeWC;
	}
	public void setActiveWC(int activeWC) {
		this.activeWC = activeWC;
	}
	public int getActiveESIC() {
		return activeESIC;
	}
	public void setActiveESIC(int activeESIC) {
		this.activeESIC = activeESIC;
	}
	public List<PlantWorkmenDTO> getPlantWorkmenList() {
		return plantWorkmenList;
	}
	public void setPlantWorkmenList(List<PlantWorkmenDTO> plantWorkmenList) {
		this.plantWorkmenList = plantWorkmenList;
	}
	public List<ExpiryDTO> getExpiryList() {
		return expiryList;
	}
	public void setExpiryList(List<ExpiryDTO> expiryList) {
		this.expiryList = expiryList;
	}
	public List<WorkOrderDTO> getActiveWOList() {
		return activeWOList;
	}
	public void setActiveWOList(List<WorkOrderDTO> activeWOList) {
		this.activeWOList = activeWOList;
	}

    // getters & setters
}
