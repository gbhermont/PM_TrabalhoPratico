package com.example.SistemaHospitalar.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.example.SistemaHospitalar.exception.RegraDeNegocioException;
import com.example.SistemaHospitalar.model.atendimento.ProcedimentoCirurgico;
import com.example.SistemaHospitalar.model.enums.Especialidade;

/**
 * Sala cirúrgica do hospital. Cada sala tem uma área cirúrgica (especialidade)
 * e guarda os procedimentos agendados para detectar conflito de horário.
 * <p>
 * "Mesmo período" é tratado de forma simples: há conflito quando outro
 * procedimento ativo usa a sala na mesma data e horário. O procedimento não
 * possui duração; se no futuro for necessário sobreposição por intervalo,
 * basta adicionar uma duração e comparar janelas.
 */
public class SalaCirurgica {

	private Long id;
	private final int numero;
	private final int andar;
	private final Especialidade areaCirurgica;
	private final List<ProcedimentoCirurgico> procedimentos = new ArrayList<>();

	public SalaCirurgica(int numero, int andar, Especialidade areaCirurgica) {
		if (numero <= 0) {
			throw new RegraDeNegocioException("O número da sala deve ser maior que zero.");
		}
		if (andar < 0) {
			throw new RegraDeNegocioException("O andar não pode ser negativo.");
		}
		this.numero = numero;
		this.andar = andar;
		this.areaCirurgica = Validacoes.exigirNaoNulo(areaCirurgica, "Área cirúrgica");
	}

	/**
	 * Indica se a sala está livre na data e horário informados (nenhum
	 * procedimento ativo ocupando o mesmo período).
	 */
	public boolean estaDisponivel(LocalDate data, LocalTime horario) {
		return procedimentos.stream()
				.noneMatch(p -> p.estaAtivo()
						&& p.getData().equals(data) && p.getHorario().equals(horario));
	}

	/** Chamado pelo próprio procedimento ao ser criado; não deve ser usado diretamente. */
	public void vincularProcedimento(ProcedimentoCirurgico procedimento) {
		if (!procedimentos.contains(procedimento)) {
			procedimentos.add(procedimento);
		}
	}

	public List<ProcedimentoCirurgico> getProcedimentos() {
		return Collections.unmodifiableList(procedimentos);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public int getNumero() {
		return numero;
	}

	public int getAndar() {
		return andar;
	}

	public Especialidade getAreaCirurgica() {
		return areaCirurgica;
	}
}
