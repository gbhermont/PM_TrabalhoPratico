package com.example.SistemaHospitalar.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.SistemaHospitalar.dto.SalaRequest;
import com.example.SistemaHospitalar.dto.SalaResponse;
import com.example.SistemaHospitalar.model.enums.Especialidade;
import com.example.SistemaHospitalar.service.SalaCirurgicaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/salas")
public class SalaCirurgicaController {

	private final SalaCirurgicaService service;

	public SalaCirurgicaController(SalaCirurgicaService service) {
		this.service = service;
	}

	@PostMapping
	public ResponseEntity<SalaResponse> criar(@Valid @RequestBody SalaRequest request,
			UriComponentsBuilder uriBuilder) {
		SalaResponse criada = service.criar(request);
		URI location = uriBuilder.path("/salas/{id}").buildAndExpand(criada.id()).toUri();
		return ResponseEntity.created(location).body(criada);
	}

	@GetMapping
	public ResponseEntity<List<SalaResponse>> listar(
			@RequestParam(required = false) String areaCirurgica) {
		return ResponseEntity.ok(service.listar(converterArea(areaCirurgica)));
	}

	@GetMapping("/{id}")
	public ResponseEntity<SalaResponse> buscar(@PathVariable Long id) {
		return ResponseEntity.ok(service.buscar(id));
	}

	@PutMapping("/{id}")
	public ResponseEntity<SalaResponse> atualizar(@PathVariable Long id,
			@Valid @RequestBody SalaRequest request) {
		return ResponseEntity.ok(service.atualizar(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> remover(@PathVariable Long id) {
		service.remover(id);
		return ResponseEntity.noContent().build();
	}

	private Especialidade converterArea(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		try {
			return Especialidade.valueOf(valor);
		} catch (IllegalArgumentException ex) {
			throw new IllegalArgumentException("Área cirúrgica inválida: " + valor);
		}
	}
}
