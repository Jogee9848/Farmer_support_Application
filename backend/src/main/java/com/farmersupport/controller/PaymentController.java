package com.farmersupport.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.farmersupport.dao.TransactionDAO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Value("${app.upi.merchant-vpa}")
    private String merchantVpa;

    private final TransactionDAO transactionDAO;

    public PaymentController(TransactionDAO transactionDAO) {
        this.transactionDAO = transactionDAO;
    }

    @GetMapping("/qr")
    public ResponseEntity<Map<String, Object>> generateQr(
            @RequestParam String amount,
            @RequestParam(required = false) Long farmerId,
            @RequestParam(required = false, defaultValue = "Farmer Support Payment") String purpose) {
        try {
            String upiLink = String.format(
                "upi://pay?pa=%s&pn=FarmerSupportApp&am=%s&cu=INR&tn=%s",
                merchantVpa, amount, purpose.replace(" ", "%20"));

            String phonePeLink = String.format(
                "phonepe://pay?pa=%s&pn=FarmerSupportApp&am=%s&cu=INR&tn=%s",
                merchantVpa, amount, purpose.replace(" ", "%20"));
            String googlePayLink = String.format(
                "tez://upi/pay?pa=%s&pn=FarmerSupportApp&am=%s&cu=INR&tn=%s",
                merchantVpa, amount, purpose.replace(" ", "%20"));

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(upiLink, BarcodeFormat.QR_CODE, 300, 300);
            ByteArrayOutputStream pngStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngStream);
            String base64Qr = Base64.getEncoder().encodeToString(pngStream.toByteArray());

            Map<String, Object> data = new HashMap<>();
            data.put("upiLink", upiLink);
            data.put("phonePeLink", phonePeLink);
            data.put("googlePayLink", googlePayLink);
            data.put("qrCodeBase64", "data:image/png;base64," + base64Qr);
            data.put("amount", amount);
            return ResponseEntity.ok(ok(data, "QR generated"));
        } catch (WriterException | IOException e) {
            return ResponseEntity.status(500).body(ok(null, "QR generation failed: " + e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> history(@RequestParam Long farmerId) {
        return ResponseEntity.ok(ok(transactionDAO.findByFarmerId(farmerId), "Transaction history fetched"));
    }

    private Map<String, Object> ok(Object data, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", true);
        map.put("data", data);
        map.put("message", message);
        return map;
    }
}
