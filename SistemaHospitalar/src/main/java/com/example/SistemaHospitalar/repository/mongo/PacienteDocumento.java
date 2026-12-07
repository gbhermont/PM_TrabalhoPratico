package com.example.SistemaHospitalar.repository.mongo;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Representação persistida de {@link com.example.SistemaHospitalar.model.Paciente}.
 * Guarda apenas os dados próprios do paciente; os atendimentos e internações são
 * reconstruídos a partir das suas próprias coleções, evitando duplicar o grafo.
 */
@Document("pacientes")
record PacienteDocumento(
		@Id Long id,
		String nome,
		String cpf,
		LocalDate dataNascimento,
		String telefone,
		String endereco,
		String email) {
}
