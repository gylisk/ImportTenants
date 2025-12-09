package com.byfrost.importmodule.infrastructure.clients;

import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Component
public class ForsetiClient {
    
    private final RestTemplate restTemplate;
    private final String forsetiBaseUrl;
    
    public ForsetiClient() {
        this.restTemplate = new RestTemplate();
        this.forsetiBaseUrl = "http://localhost:8080/api/v1/forseti";
    }
    
    public String createTenant(String name, String code) {
        // Crear el payload que espera el CreateTenantCommand existente
        Map<String, Object> requestBody = Map.of(
            "name", name,
            "code", code,
            "visible", true,
            "isSystem", false
        );
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<Map<String, Object>> request = 
            new HttpEntity<>(requestBody, headers);
        
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                forsetiBaseUrl + "/tenants",
                request,
                Map.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && 
                response.getBody() != null) {
                // Asume que la respuesta tiene un campo 'id' o 'tenantId'
                return response.getBody().get("id").toString();
            }
            throw new RuntimeException("Error creando tenant: " + response.getStatusCode());
            
        } catch (Exception e) {
            throw new RuntimeException("Error llamando a Forseti: " + e.getMessage(), e);
        }
    }
}