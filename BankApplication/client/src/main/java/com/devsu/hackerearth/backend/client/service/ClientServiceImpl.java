package com.devsu.hackerearth.backend.client.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;
import com.devsu.hackerearth.backend.client.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.client.model.Client;


@Service
public class ClientServiceImpl implements ClientService {

	private final ClientRepository clientRepository;

	public ClientServiceImpl(ClientRepository clientRepository) {
		this.clientRepository = clientRepository;
	}

	@Override
	public List<ClientDto> getAll() {
		// Get all clients
		return clientRepository.findAll()
				.stream()
				.map(this::mapToDto)
				.collect(Collectors.toList());
	}

	@Override
	public ClientDto getById(Long id) {
		// Get clients by id
		Client client = clientRepository.findById(id)
						.orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

		return mapToDto(client);
	}

	@Override
	public ClientDto create(ClientDto clientDto) {
		// Create client
		Client client = mapToEntity(clientDto);
		Client saved = clientRepository.save(client);

		return mapToDto(saved);
	}

	@Override
	public ClientDto update(ClientDto clientDto) {
		// Update client
		Client existing = clientRepository.findById(clientDto.getId())
						.orElseThrow(() -> new ResourceNotFoundException("Client not found"));

		existing.setName(clientDto.getName());
		existing.setDni(clientDto.getDni());
		existing.setGender(clientDto.getGender());
		existing.setAge(clientDto.getAge());
		existing.setAddress(clientDto.getAddress());
		existing.setPhone(clientDto.getPhone());
		existing.setActive(clientDto.isActive());
		
		Client updated = clientRepository.save(existing);
		
		return mapToDto(updated);
	}

	@Override
    public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {
        // Partial update account
		Client existing = clientRepository.findById(id)
						.orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));
		existing.setActive(partialClientDto.isActive());

		Client updated = clientRepository.save(existing);

		return mapToDto(updated);
    }

	@Override
	public void deleteById(Long id) {
		// Delete client
		if (!clientRepository.existsById(id)) {
			throw new ResourceNotFoundException("Client not found with id: " + id);
			
		}
		clientRepository.deleteById(id);
	}

	//

	private ClientDto mapToDto (Client client){
		ClientDto dto = new ClientDto();
		dto.setId(client.getId());
		dto.setName(client.getName());
		dto.setDni(client.getDni());
		dto.setGender(client.getGender());
		dto.setAge(client.getAge());
		dto.setAddress(client.getAddress());
		dto.setPhone(client.getPhone());
		dto.setActive(client.isActive());
		return dto;
	}

	private Client mapToEntity(ClientDto dto){
		Client client = new Client();
		client.setName(dto.getName());
		client.setDni(dto.getDni());
		client.setGender(dto.getGender());
		client.setPassword(dto.getPassword());
		client.setAge(dto.getAge());
		client.setAddress(dto.getAddress());
		client.setPhone(dto.getPhone());

		return client;

	}

}
