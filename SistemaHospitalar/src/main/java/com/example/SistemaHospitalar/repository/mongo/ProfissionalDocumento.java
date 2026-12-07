package com.example.SistemaHospitalar.repository.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.example.SistemaHospitalar.model.enums.CategoriaProfissional;
import com.example.SistemaHospitalar.model.enums.Especialidade;

/**
 * Representação persistida de
 * {@link com.example.SistemaHospitalar.model.profissional.ProfissionalSaude}.
 * A {@code categoria} indica qual subclasse reconstruir; a {@code especialidade}
 * só é usada por especialistas e cirurgiões. O histórico de procedimentos do
 * cirurgião não é persistido aqui: é reconstruído a partir dos procedimentos
 * concluídos ao carregar os atendimentos.
 */
@Document("profissionais")
record ProfissionalDocumento(
		@Id Long id,
		CategoriaProfissional categoria,
		String nome,
		String registroProfissional,
		String telefone,
		String email,
		Especialidade especialidade) {
}
