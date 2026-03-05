package com.devsu.hackerearth.backend.account.integration;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ClientIntegrationService {
    
    private final RestTemplate restTemplate;

    public ClientIntegrationService(RestTemplate restTemplate){
        this.restTemplate = restTemplate;
    }

    
    @Async
    public CompletableFuture<String> getClientNameAsynchonously(Long clientId){
        try{
            String url = "http://localhost:8081/api/clients" + clientId;
            Map<String, Object> response = restTemplate.getForObject(url, Map.class); 
            if (response != null && response.containsKey("name")) {
                return CompletableFuture.completedFuture(response.get("name").toString());
                
            }
        }catch (Exception e) {
            System.err.println("Error comunicandose con el servicio del cliente:" + e.getMessage());
        }
        return CompletableFuture.completedFuture("Cliente Desconocido");
    }
}
