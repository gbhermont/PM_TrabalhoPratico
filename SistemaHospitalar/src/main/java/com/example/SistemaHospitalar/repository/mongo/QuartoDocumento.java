package com.example.SistemaHospitalar.repository.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.example.SistemaHospitalar.model.enums.TipoQuarto;

/**
 * Representação persistida de {@link com.example.SistemaHospitalar.model.Quarto}.
 * Guarda as vagas ocupadas para restaurar a ocupação ao recarregar.
 */
@Document("quartos")
record QuartoDocumento(
		@Id Long id,
		int numero,
		int andar,
		int capacidadeMaxima,
		TipoQuarto tipo,
		int vagasOcupadas) {
}
