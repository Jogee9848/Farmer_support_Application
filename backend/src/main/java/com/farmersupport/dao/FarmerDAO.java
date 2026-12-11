package com.farmersupport.dao;

import com.farmersupport.model.Farmer;
import java.util.Optional;

public interface FarmerDAO {
    Long register(Farmer farmer);
    Optional<Farmer> findByPhone(String phoneNumber);
    Optional<Farmer> findById(Long farmerId);
    boolean existsByAadhaar(String aadhaarNumber);
    boolean existsByPhone(String phoneNumber);
    void updateLocation(Long farmerId, double lat, double lng);
}
