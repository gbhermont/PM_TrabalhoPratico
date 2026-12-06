package com.example.SistemaHospitalar.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.SistemaHospitalar.dto.IndicadorQuartosResponse;
import com.example.SistemaHospitalar.dto.TipoAtendimento;
import com.example.SistemaHospitalar.service.IndicadorService;

/**
 * Indicadores gerenciais (item 17). Respostas em JSON simples; as agregações por
 * categoria são devolvidas como objeto chave→quantidade.
 */
@RestController
@RequestMapping("/indicadores")
public class IndicadorController {

	private final IndicadorService service;

	public IndicadorController(IndicadorService service) {
		this.service = service;
	}

	/** Total de consultas realizadas (CONCLUIDA) no período [inicio, fim] inclusivo. */
	@GetMapping("/consultas-realizadas")
	public ResponseEntity<Map<String, Long>> consultasRealizadas(
			@RequestParam String inicio,
			@RequestParam String fim) {
		long total = service.consultasRealizadasNoPeriodo(converterData(inicio, "inicio"),
				converterData(fim, "fim"));
		return ResponseEntity.ok(Map.of("total", total));
	}

	/** Converte o parâmetro de data ISO (yyyy-MM-dd); formato inválido vira 400. */
	private LocalDate converterData(String valor, String campo) {
		try {
			return LocalDate.parse(valor);
		} catch (DateTimeParseException ex) {
			throw new IllegalArgumentException("Data inválida em '" + campo + "': " + valor
					+ ". Use o formato yyyy-MM-dd.");
		}
	}

	/** Quantidade de atendimentos por modalidade. */
	@GetMapping("/atendimentos-por-modalidade")
	public ResponseEntity<Map<TipoAtendimento, Long>> atendimentosPorModalidade() {
		return ResponseEntity.ok(service.atendimentosPorModalidade());
	}

	/** Quartos disponíveis e ocupados. */
	@GetMapping("/quartos")
	public ResponseEntity<IndicadorQuartosResponse> quartos() {
		return ResponseEntity.ok(service.ocupacaoQuartos());
	}

	/** Quantidade de atendimentos por profissional (ignora emergências sem médico). */
	@GetMapping("/atendimentos-por-profissional")
	public ResponseEntity<Map<String, Long>> atendimentosPorProfissional() {
		return ResponseEntity.ok(service.atendimentosPorProfissional());
	}
}
