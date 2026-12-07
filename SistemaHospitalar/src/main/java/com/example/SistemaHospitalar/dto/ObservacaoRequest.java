package com.example.SistemaHospitalar.dto;

import com.example.SistemaHospitalar.model.enums.MomentoObservacao;

import jakarta.validation.constraints.NotBlank;

/**
 * Registro de observação de um atendimento. {@code momento} só é usado em
 * procedimentos cirúrgicos (pré ou pós-operatória); nas consultas é ignorado.
 */
public record ObservacaoRequest(
		@NotBlank(message = "Texto é obrigatório") String texto,
		MomentoObservacao momento
) {
}
