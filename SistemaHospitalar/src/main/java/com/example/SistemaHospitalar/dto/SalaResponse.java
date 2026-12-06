package com.example.SistemaHospitalar.dto;

import com.example.SistemaHospitalar.model.enums.Especialidade;

public record SalaResponse(
		Long id,
		int numero,
		int andar,
		Especialidade areaCirurgica
) {
}
