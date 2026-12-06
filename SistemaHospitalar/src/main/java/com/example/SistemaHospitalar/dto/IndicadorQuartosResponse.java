package com.example.SistemaHospitalar.dto;

/**
 * Indicador de ocupação dos quartos: quantos estão disponíveis e quantos ocupados.
 */
public record IndicadorQuartosResponse(
		long disponiveis,
		long ocupados
) {
}
