package com.example.SistemaHospitalar.dto;

import com.example.SistemaHospitalar.model.enums.Especialidade;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Dados de entrada para criar/atualizar uma sala cirúrgica. A área cirúrgica
 * define para quais procedimentos (e cirurgiões) a sala é habilitada.
 */
public record SalaRequest(
		@NotNull(message = "Número é obrigatório") @Min(value = 1, message = "Número deve ser maior que zero") Integer numero,
		@NotNull(message = "Andar é obrigatório") @Min(value = 0, message = "Andar não pode ser negativo") Integer andar,
		@NotNull(message = "Área cirúrgica é obrigatória") Especialidade areaCirurgica
) {
}
