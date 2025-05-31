package com.example.FoodDelivery.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@Service
public class CloudinaryService {

    @Value("${cloudinary.cloud_name}")
    private String cloudName;

    @Value("${cloudinary.api_key}")
    private String apiKey;

    @Value("${cloudinary.api_secret}")
    private String apiSecret;

    private String generateSignature(long timestamp, String folder) throws Exception {
        String toSign = "folder=" + folder + "&timestamp=" + timestamp + apiSecret;
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] hash = md.digest(toSign.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public String uploadImage(MultipartFile file, String folder) throws Exception {
        long timestamp = System.currentTimeMillis() / 1000;
        String signature = generateSignature(timestamp, folder);

        String boundary = UUID.randomUUID().toString().replace("-", "");
        String uploadUrl = "https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload";

        URL url = new URL(uploadUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

        try (OutputStream out = conn.getOutputStream()) {
            writePart(out, boundary, "api_key", apiKey, null, null);
            writePart(out, boundary, "timestamp", String.valueOf(timestamp), null, null);
            writePart(out, boundary, "signature", signature, null, null);
            writePart(out, boundary, "folder", folder, null, null);
            writePart(out, boundary, "file", null, file.getOriginalFilename(), file.getContentType());
            out.write(file.getBytes());
            out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        }

        int status = conn.getResponseCode();
        String body = new String(
                (status == 200 ? conn.getInputStream() : conn.getErrorStream()).readAllBytes(),
                StandardCharsets.UTF_8
        );

        if (status == 200) {
            int start = body.indexOf("\"secure_url\":\"") + 14;
            int end   = body.indexOf("\"", start);
            return body.substring(start, end);
        } else {
            throw new RuntimeException("Cloudinary error: " + body);
        }
    }

    private void writePart(OutputStream out, String boundary, String name,
                           String value, String filename, String contentType) throws Exception {
        StringBuilder header = new StringBuilder("--" + boundary + "\r\n");
        header.append("Content-Disposition: form-data; name=\"").append(name).append("\"");
        if (filename != null) {
            header.append("; filename=\"").append(filename).append("\"");
        }
        header.append("\r\n");
        if (contentType != null) {
            header.append("Content-Type: ").append(contentType).append("\r\n");
        }
        header.append("\r\n");
        out.write(header.toString().getBytes(StandardCharsets.UTF_8));
        if (value != null) {
            out.write(value.getBytes(StandardCharsets.UTF_8));
            out.write("\r\n".getBytes(StandardCharsets.UTF_8));
        }
    }
}
