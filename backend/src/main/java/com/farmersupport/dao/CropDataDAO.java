package com.farmersupport.dao;

import com.farmersupport.model.CropData;
import java.util.List;

public interface CropDataDAO {
    Long save(CropData cropData);
    List<CropData> findByFarmerId(Long farmerId);
}
