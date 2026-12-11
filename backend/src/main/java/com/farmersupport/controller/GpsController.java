package com.farmersupport.controller;

import com.farmersupport.dao.FarmerDAO;
import com.farmersupport.model.Farmer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/gps")
public class GpsController {

    private final FarmerDAO farmerDAO;

    public GpsController(FarmerDAO farmerDAO) {
        this.farmerDAO = farmerDAO;
    }

    @GetMapping("/location")
    public ResponseEntity<Map<String, Object>> location(@RequestParam Long farmerId) {
        return farmerDAO.findById(farmerId)
            .<ResponseEntity<Map<String, Object>>>map(farmer -> {
                Map<String, Object> data = new HashMap<>();
                data.put("latitude", farmer.getLatitude());
                data.put("longitude", farmer.getLongitude());
                data.put("nearestProcurementCenter", "Mandal Paddy Procurement Center, " + farmer.getDistrict());
                data.put("googleMapsNavLink", String.format(
                    "https://www.google.com/maps/dir/?api=1&destination=%s,%s",
                    farmer.getLatitude(), farmer.getLongitude()));
                return ResponseEntity.ok(ok(data, "Location fetched"));
            })
            .orElse(ResponseEntity.status(404).body(ok(null, "Farmer not found")));
    }

    @PostMapping("/location")
    public ResponseEntity<Map<String, Object>> updateLocation(@RequestBody Map<String, Object> body) {
        Long farmerId = Long.valueOf(body.get("farmerId").toString());
        double lat = Double.parseDouble(body.get("latitude").toString());
        double lng = Double.parseDouble(body.get("longitude").toString());
        farmerDAO.updateLocation(farmerId, lat, lng);
        return ResponseEntity.ok(ok(null, "Location updated"));
    }

    private Map<String, Object> ok(Object data, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", true);
        map.put("data", data);
        map.put("message", message);
        return map;
    }
}
