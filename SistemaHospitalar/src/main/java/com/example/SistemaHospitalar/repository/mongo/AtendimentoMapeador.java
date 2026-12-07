package com.example.SistemaHospitalar.repository.mongo;

import java.time.LocalDate;
import java.time.LocalTime;

import com.example.SistemaHospitalar.dto.TipoAtendimento;
import com.example.SistemaHospitalar.model.Paciente;
import com.example.SistemaHospitalar.model.SalaCirurgica;
import com.example.SistemaHospitalar.model.atendimento.Atendimento;
import com.example.SistemaHospitalar.model.atendimento.AtendimentoEmergencia;
import com.example.SistemaHospitalar.model.atendimento.Consulta;
import com.example.SistemaHospitalar.model.atendimento.ConsultaEspecializada;
import com.example.SistemaHospitalar.model.atendimento.ConsultaRotina;
import com.example.SistemaHospitalar.model.atendimento.ProcedimentoCirurgico;
import com.example.SistemaHospitalar.model.enums.Especialidade;
import com.example.SistemaHospitalar.model.enums.Prioridade;
import com.example.SistemaHospitalar.model.enums.TipoCirurgia;
import com.example.SistemaHospitalar.model.profissional.Cirurgiao;
import com.example.SistemaHospitalar.model.profissional.ClinicoGeral;
import com.example.SistemaHospitalar.model.profissional.Especialista;
import com.example.SistemaHospitalar.model.profissional.ProfissionalSaude;

/**
 * Converte qualquer modalidade de {@link Atendimento} para
 * {@link AtendimentoDocumento} e vice-versa. A reidratação não usa os construtores
 * das modalidades (que chamam {@code registrar()} e revalidariam a agenda): cria
 * uma instância de apoio da modalidade correta, sobrescreve os campos com os
 * valores reais (situação, status, datas efetivas) e religa o atendimento ao grafo
 * compartilhado (paciente, profissional e sala).
 */
class AtendimentoMapeador implements MapeadorMongo<Atendimento, AtendimentoDocumento> {

	private final ResolvedorDeReferencias resolvedor;

	AtendimentoMapeador(ResolvedorDeReferencias resolvedor) {
		this.resolvedor = resolvedor;
	}

	@Override
	public String nomeDaSequencia() {
		return "atendimentos";
	}

	@Override
	public Class<AtendimentoDocumento> tipoDoDocumento() {
		return AtendimentoDocumento.class;
	}

	@Override
	public Long idDe(Atendimento entidade) {
		return entidade.getId();
	}

	@Override
	public void definirId(Atendimento entidade, Long id) {
		entidade.setId(id);
	}

	@Override
	public AtendimentoDocumento paraDocumento(Atendimento a) {
		Long profissionalId = a.getProfissional() == null ? null : a.getProfissional().getId();
		TipoAtendimento tipo = tipoDe(a);

		SituacaoConsultaDados consulta = SituacaoConsultaDados.de(a);
		EmergenciaDados emergencia = EmergenciaDados.de(a);
		ProcedimentoDados procedimento = ProcedimentoDados.de(a);

		return new AtendimentoDocumento(
				a.getId(), tipo, a.getPaciente().getId(), profissionalId,
				a.getData(), a.getHorario(), a.getMotivo(),
				consulta.situacao(), consulta.observacoesMedicas(), consulta.especialidade(),
				emergencia.prioridade(), emergencia.status(),
				procedimento.salaId(), procedimento.tipoCirurgia(), procedimento.status(),
				procedimento.observacoesPre(), procedimento.observacoesPos(),
				procedimento.dataEfetiva(), procedimento.horarioEfetivo());
	}

	@Override
	public Atendimento paraEntidade(AtendimentoDocumento d) {
		Paciente paciente = resolvedor.paciente(d.pacienteId());
		ProfissionalSaude profissional = resolvedor.profissional(d.profissionalId());
		SalaCirurgica sala = resolvedor.sala(d.salaId());

		Atendimento atendimento = switch (d.tipo()) {
			case ROTINA -> reidratarRotina(d, paciente, profissional);
			case ESPECIALIZADA -> reidratarEspecializada(d, paciente, profissional);
			case EMERGENCIA -> reidratarEmergencia(d, paciente, profissional);
			case CIRURGICO -> reidratarCirurgico(d, paciente, profissional, sala);
		};

		Hidratador.definirCampo(atendimento, "id", d.id());
		Hidratador.definirCampo(atendimento, "paciente", paciente);
		Hidratador.definirCampo(atendimento, "profissional", profissional);
		Hidratador.definirCampo(atendimento, "data", d.data());
		Hidratador.definirCampo(atendimento, "horario", d.horario());
		Hidratador.definirCampo(atendimento, "motivo", d.motivo());

		// Religa ao grafo compartilhado, como fariam registrar()/reservarSala().
		if (paciente != null) {
			paciente.vincularAtendimento(atendimento);
		}
		if (profissional != null) {
			profissional.vincularAtendimento(atendimento);
		}
		if (atendimento instanceof ProcedimentoCirurgico procedimento && sala != null) {
			sala.vincularProcedimento(procedimento);
		}
		return atendimento;
	}

	private Atendimento reidratarRotina(AtendimentoDocumento d, Paciente paciente, ProfissionalSaude profissional) {
		ConsultaRotina apoio = new ConsultaRotina(pacienteApoio(), clinicoApoio(),
				LocalDate.of(2000, 1, 1), LocalTime.of(0, 0), "apoio");
		aplicarSituacao(apoio, d);
		return apoio;
	}

	private Atendimento reidratarEspecializada(AtendimentoDocumento d, Paciente paciente,
			ProfissionalSaude profissional) {
		Especialidade area = d.especialidade();
		ConsultaEspecializada apoio = new ConsultaEspecializada(pacienteApoio(), especialistaApoio(area), area,
				LocalDate.of(2000, 1, 1), LocalTime.of(0, 0), "apoio");
		aplicarSituacao(apoio, d);
		return apoio;
	}

	private Atendimento reidratarEmergencia(AtendimentoDocumento d, Paciente paciente,
			ProfissionalSaude profissional) {
		AtendimentoEmergencia apoio = new AtendimentoEmergencia(pacienteApoio(),
				d.prioridade() == null ? Prioridade.BAIXA : d.prioridade(), "apoio",
				LocalDate.of(2000, 1, 1), LocalTime.of(0, 0));
		Hidratador.definirCampo(apoio, "prioridade", d.prioridade());
		Hidratador.definirCampo(apoio, "status", d.statusEmergencia());
		return apoio;
	}

	private Atendimento reidratarCirurgico(AtendimentoDocumento d, Paciente paciente,
			ProfissionalSaude profissional, SalaCirurgica sala) {
		Especialidade area = sala == null ? Especialidade.CIRURGIA_GERAL : sala.getAreaCirurgica();
		ProcedimentoCirurgico apoio = new ProcedimentoCirurgico(pacienteApoio(), cirurgiaoApoio(area),
				LocalDate.of(2000, 1, 1), LocalTime.of(0, 0), "apoio",
				d.tipoCirurgia() == null ? TipoCirurgia.ELETIVA : d.tipoCirurgia(), null, salaApoio(area));
		Hidratador.definirCampo(apoio, "sala", sala);
		Hidratador.definirCampo(apoio, "status", d.statusProcedimento());
		Hidratador.definirCampo(apoio, "observacoesPreOperatorias", d.observacoesPreOperatorias());
		Hidratador.definirCampo(apoio, "observacoesPosOperatorias", d.observacoesPosOperatorias());
		Hidratador.definirCampo(apoio, "dataEfetiva", d.dataEfetiva());
		Hidratador.definirCampo(apoio, "horarioEfetivo", d.horarioEfetivo());
		return apoio;
	}

	private void aplicarSituacao(Consulta consulta, AtendimentoDocumento d) {
		Hidratador.definirCampo(consulta, "situacao", d.situacao());
		Hidratador.definirCampo(consulta, "observacoesMedicas", d.observacoesMedicas());
	}

	private static TipoAtendimento tipoDe(Atendimento a) {
		if (a instanceof ConsultaRotina) {
			return TipoAtendimento.ROTINA;
		}
		if (a instanceof ConsultaEspecializada) {
			return TipoAtendimento.ESPECIALIZADA;
		}
		if (a instanceof AtendimentoEmergencia) {
			return TipoAtendimento.EMERGENCIA;
		}
		return TipoAtendimento.CIRURGICO;
	}

	// Instâncias de apoio para servir de molde; os valores reais são aplicados depois.
	private static Paciente pacienteApoio() {
		return new Paciente("apoio", "00000000000", LocalDate.of(2000, 1, 1), null, null, null);
	}

	private static ClinicoGeral clinicoApoio() {
		return new ClinicoGeral("apoio", "APOIO", null, null);
	}

	private static Especialista especialistaApoio(Especialidade area) {
		return new Especialista("apoio", "APOIO", null, null, area);
	}

	private static Cirurgiao cirurgiaoApoio(Especialidade area) {
		return new Cirurgiao("apoio", "APOIO", null, null, area);
	}

	private static SalaCirurgica salaApoio(Especialidade area) {
		return new SalaCirurgica(1, 0, area);
	}

	/** Dados de consulta (rotina/especializada) extraídos para o documento. */
	private record SituacaoConsultaDados(
			com.example.SistemaHospitalar.model.enums.SituacaoConsulta situacao,
			String observacoesMedicas,
			Especialidade especialidade) {

		static SituacaoConsultaDados de(Atendimento a) {
			if (a instanceof ConsultaEspecializada ce) {
				return new SituacaoConsultaDados(ce.getSituacao(), ce.getObservacoesMedicas(), ce.getEspecialidade());
			}
			if (a instanceof Consulta c) {
				return new SituacaoConsultaDados(c.getSituacao(), c.getObservacoesMedicas(), null);
			}
			return new SituacaoConsultaDados(null, null, null);
		}
	}

	/** Dados de emergência extraídos para o documento. */
	private record EmergenciaDados(Prioridade prioridade,
			com.example.SistemaHospitalar.model.enums.StatusEmergencia status) {

		static EmergenciaDados de(Atendimento a) {
			if (a instanceof AtendimentoEmergencia e) {
				return new EmergenciaDados(e.getPrioridade(), e.getStatus());
			}
			return new EmergenciaDados(null, null);
		}
	}

	/** Dados de procedimento cirúrgico extraídos para o documento. */
	private record ProcedimentoDados(Long salaId, TipoCirurgia tipoCirurgia,
			com.example.SistemaHospitalar.model.enums.StatusProcedimento status,
			String observacoesPre, String observacoesPos,
			LocalDate dataEfetiva, LocalTime horarioEfetivo) {

		static ProcedimentoDados de(Atendimento a) {
			if (a instanceof ProcedimentoCirurgico p) {
				Long salaId = p.getSala() == null ? null : p.getSala().getId();
				return new ProcedimentoDados(salaId, p.getTipoCirurgia(), p.getStatus(),
						p.getObservacoesPreOperatorias(), p.getObservacoesPosOperatorias(),
						p.getDataEfetiva(), p.getHorarioEfetivo());
			}
			return new ProcedimentoDados(null, null, null, null, null, null, null);
		}
	}
}
