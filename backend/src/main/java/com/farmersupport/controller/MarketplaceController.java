package com.farmersupport.controller;

import com.farmersupport.dao.MarketplaceDAO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/marketplace")
public class MarketplaceController {

    private final MarketplaceDAO marketplaceDAO;

    private static final Map<String, BigDecimal> MSP_BY_CROP = Map.of(
        "Paddy", new BigDecimal("23.00"),
        "Wheat", new BigDecimal("25.50"),
        "Maize", new BigDecimal("22.25"),
        "Cotton", new BigDecimal("70.00"),
        "Groundnut", new BigDecimal("65.00"),
        "Sugarcane", new BigDecimal("3.40"),
        "Soybean", new BigDecimal("48.00"),
        "Jowar", new BigDecimal("34.00")
    );

    public MarketplaceController(MarketplaceDAO marketplaceDAO) {
        this.marketplaceDAO = marketplaceDAO;
    }

    @PostMapping("/list")
    public ResponseEntity<Map<String, Object>> list(@RequestBody Map<String, Object> body) {
        Long farmerId = Long.valueOf(body.get("farmerId").toString());
        String cropType = (String) body.getOrDefault("cropType", "Paddy");
        BigDecimal qty = new BigDecimal(body.get("quantityKg").toString());
        BigDecimal price = new BigDecimal(body.get("expectedPrice").toString());
        String saleType = (String) body.getOrDefault("saleType", "OPEN_MARKET");

        Long listingId = marketplaceDAO.createListing(farmerId, cropType, qty, price, saleType);
        return ResponseEntity.ok(ok(Map.of("listingId", listingId), "Listed on marketplace"));
    }

    @PostMapping("/buy")
    public ResponseEntity<Map<String, Object>> buy(@RequestBody Map<String, Object> body) {
        Long listingId = Long.valueOf(body.get("listingId").toString());
        Long buyerId = Long.valueOf(body.get("buyerId").toString());
        String buyerType = (String) body.getOrDefault("buyerType", "TRADER");

        marketplaceDAO.markSold(listingId, buyerId, buyerType);
        return ResponseEntity.ok(ok(Map.of("listingId", listingId, "status", "SOLD"), "Purchase confirmed"));
    }

    @PostMapping("/sell-to-govt")
    public ResponseEntity<Map<String, Object>> sellToGovt(@RequestBody Map<String, Object> body) {
        Long farmerId = Long.valueOf(body.get("farmerId").toString());
        String cropType = (String) body.getOrDefault("cropType", "Paddy");
        BigDecimal qty = new BigDecimal(body.get("quantityKg").toString());
        String procurementCenter = (String) body.getOrDefault("procurementCenter", "Nearest Govt Procurement Center");

        BigDecimal mspPrice = MSP_BY_CROP.getOrDefault(cropType, MSP_BY_CROP.get("Paddy"));

        Long listingId = marketplaceDAO.sellDirectToGovernment(farmerId, cropType, qty, mspPrice, procurementCenter);
        BigDecimal totalAmount = qty.multiply(mspPrice);

        Map<String, Object> data = new HashMap<>();
        data.put("listingId", listingId);
        data.put("cropType", cropType);
        data.put("mspPricePerKg", mspPrice);
        data.put("quantityKg", qty);
        data.put("totalPayoutEstimate", totalAmount);
        data.put("procurementCenter", procurementCenter);
        data.put("status", "SOLD_TO_GOVERNMENT");
        return ResponseEntity.ok(ok(data, cropType + " sold directly to government at MSP. Payment will be credited to your linked bank/UPI account."));
    }

    @GetMapping("/msp-rates")
    public ResponseEntity<Map<String, Object>> mspRates() {
        return ResponseEntity.ok(ok(MSP_BY_CROP, "Current MSP rates fetched"));
    }

    @GetMapping("/listings")
    public ResponseEntity<Map<String, Object>> listings(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String saleType) {
        return ResponseEntity.ok(ok(marketplaceDAO.findListings(status, saleType), "Listings fetched"));
    }

    private Map<String, Object> ok(Object data, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", true);
        map.put("data", data);
        map.put("message", message);
        return map;
    }
}
