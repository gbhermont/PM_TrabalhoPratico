package com.example.SistemaHospitalar.exception;

/**
 * Lançada quando se tenta ocupar uma vaga em um quarto que já atingiu sua
 * capacidade máxima, ou seja, o quarto está sem vagas disponíveis.
 */
public class QuartoSemVagasException extends RegraDeNegocioException {

	public QuartoSemVagasException(String mensagem) {
		super(mensagem);
	}
}
