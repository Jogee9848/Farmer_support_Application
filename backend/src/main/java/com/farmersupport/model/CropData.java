package com.farmersupport.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CropData {
    private Long cropId;
    private Long farmerId;
    private String cropType;
    private BigDecimal acreage;
    private String season;
    private BigDecimal expectedYieldKg;
    private BigDecimal actualYieldKg;
    private LocalDate sowingDate;
    private LocalDate harvestDate;

    public CropData() {}

    public Long getCropId() { return cropId; }
    public void setCropId(Long cropId) { this.cropId = cropId; }
    public Long getFarmerId() { return farmerId; }
    public void setFarmerId(Long farmerId) { this.farmerId = farmerId; }
    public String getCropType() { return cropType; }
    public void setCropType(String cropType) { this.cropType = cropType; }
    public BigDecimal getAcreage() { return acreage; }
    public void setAcreage(BigDecimal acreage) { this.acreage = acreage; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
    public BigDecimal getExpectedYieldKg() { return expectedYieldKg; }
    public void setExpectedYieldKg(BigDecimal expectedYieldKg) { this.expectedYieldKg = expectedYieldKg; }
    public BigDecimal getActualYieldKg() { return actualYieldKg; }
    public void setActualYieldKg(BigDecimal actualYieldKg) { this.actualYieldKg = actualYieldKg; }
    public LocalDate getSowingDate() { return sowingDate; }
    public void setSowingDate(LocalDate sowingDate) { this.sowingDate = sowingDate; }
    public LocalDate getHarvestDate() { return harvestDate; }
    public void setHarvestDate(LocalDate harvestDate) { this.harvestDate = harvestDate; }
}
