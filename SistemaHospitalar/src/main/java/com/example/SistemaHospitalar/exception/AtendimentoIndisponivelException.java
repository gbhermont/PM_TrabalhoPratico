package com.example.SistemaHospitalar.exception;

/**
 * Lançada quando um atendimento não pode ser realizado por indisponibilidade de horário:
 * o horário já está ocupado ou o paciente possui outro atendimento simultâneo.
 */
public class AtendimentoIndisponivelException extends RegraDeNegocioException {

	public AtendimentoIndisponivelException(String mensagem) {
		super(mensagem);
	}
}
