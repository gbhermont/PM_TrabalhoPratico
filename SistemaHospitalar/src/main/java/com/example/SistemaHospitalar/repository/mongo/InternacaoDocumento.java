package com.example.SistemaHospitalar.repository.mongo;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Representação persistida de
 * {@link com.example.SistemaHospitalar.model.Internacao}. Os agregados
 * referenciados (paciente, profissional, quarto) são guardados por id e
 * reanexados ao carregar.
 */
@Document("internacoes")
record InternacaoDocumento(
		@Id Long id,
		Long pacienteId,
		Long profissionalId,
		Long quartoId,
		LocalDate dataEntrada,
		LocalDate dataPrevistaAlta,
		LocalDate dataEfetivaAlta,
		String observacoes) {
}
