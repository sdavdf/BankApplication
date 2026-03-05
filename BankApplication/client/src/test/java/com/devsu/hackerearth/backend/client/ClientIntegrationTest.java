package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ClientIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ClientRepository clientRepository;

    void tearDown() {
        //limpiamos db para mantener el aislamiento
        clientRepository.deleteAll();
    }

    void shouldCreateClientSuccessfully(){

        //arrange
        ClientDto newClient = buildValidClientDto();

        // act
        ResponseEntity<ClientDto> response = restTemplate.postForEntity("/api/clients", newClient, ClientDto.class);
        
        //assert

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getId());
        assertTrue(response.getBody().getId() > 0);
        assertEquals("David", response.getBody().getName());

    }


    private ClientDto buildValidClientDto(){
        return new ClientDto(null, "123456", "David", "123", "M", 26, "Address", "9999999999", true);
    }  
}
