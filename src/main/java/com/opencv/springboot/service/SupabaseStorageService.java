package com.opencv.springboot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import org.springframework.http.*;

@Service
public class SupabaseStorageService {

    @Value("${supabase.url}")
    private String supabaseUrl;

   // @Value("${supabase.service.key}")
    private String serviceKey="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InBqcWRibG5wYmFsbndwdWxxcWJuIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc1MTMxNzYwOSwiZXhwIjoyMDY2ODkzNjA5fQ.Cj1wLk-jgJ44VxdDKAGO8BtSNEvDh01Djzt0AjB3DY4";

    @Value("${supabase.bucket}")
    private String bucket;

    private final RestTemplate restTemplate = new RestTemplate();

    public String uploadImage(byte[] imageBytes, String fileName) {

        String objectPath = bucket + "/" + fileName;
        String uploadUrl = supabaseUrl + "/storage/v1/object/" + objectPath;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + serviceKey);
        headers.set("x-upsert", "true");
        headers.setContentType(MediaType.IMAGE_JPEG);

        HttpEntity<byte[]> entity = new HttpEntity<>(imageBytes, headers);

        restTemplate.exchange(
                uploadUrl,
                HttpMethod.PUT,
                entity,
                String.class
        );

        return supabaseUrl + "/storage/v1/object/public/" + objectPath;
    }
}
