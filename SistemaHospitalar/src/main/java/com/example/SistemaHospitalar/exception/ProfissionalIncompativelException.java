package com.example.SistemaHospitalar.exception;

/**
 * Lançada quando o profissional não é compatível com o atendimento solicitado:
 * não possui a especialidade exigida ou não está habilitado para o procedimento.
 */
public class ProfissionalIncompativelException extends RegraDeNegocioException {

	public ProfissionalIncompativelException(String mensagem) {
		super(mensagem);
	}
}
