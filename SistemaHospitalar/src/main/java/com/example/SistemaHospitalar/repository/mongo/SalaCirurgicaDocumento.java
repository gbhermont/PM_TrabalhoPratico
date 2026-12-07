package com.example.SistemaHospitalar.repository.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.example.SistemaHospitalar.model.enums.Especialidade;

/**
 * Representação persistida de
 * {@link com.example.SistemaHospitalar.model.SalaCirurgica}. Guarda apenas os
 * dados próprios da sala; a lista de procedimentos é religada ao carregar os
 * atendimentos.
 */
@Document("salas")
record SalaCirurgicaDocumento(
		@Id Long id,
		int numero,
		int andar,
		Especialidade areaCirurgica) {
}
