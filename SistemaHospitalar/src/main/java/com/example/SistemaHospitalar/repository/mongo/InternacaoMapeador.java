package com.example.SistemaHospitalar.repository.mongo;

import java.time.LocalDate;

import com.example.SistemaHospitalar.model.Internacao;
import com.example.SistemaHospitalar.model.Paciente;
import com.example.SistemaHospitalar.model.Quarto;
import com.example.SistemaHospitalar.model.enums.TipoQuarto;
import com.example.SistemaHospitalar.model.profissional.ClinicoGeral;
import com.example.SistemaHospitalar.model.profissional.ProfissionalSaude;

/**
 * Converte {@link Internacao} para {@link InternacaoDocumento} e vice-versa. Os
 * agregados referenciados são resolvidos pelo {@link ResolvedorDeReferencias}
 * (mesmas instâncias do grafo). A reidratação não usa o construtor de
 * {@link Internacao} (que validaria e ocuparia vaga): cria uma instância de apoio
 * e sobrescreve os campos com os valores reais, inclusive a alta efetiva.
 */
class InternacaoMapeador implements MapeadorMongo<Internacao, InternacaoDocumento> {

	private final ResolvedorDeReferencias resolvedor;

	InternacaoMapeador(ResolvedorDeReferencias resolvedor) {
		this.resolvedor = resolvedor;
	}

	@Override
	public String nomeDaSequencia() {
		return "internacoes";
	}

	@Override
	public Class<InternacaoDocumento> tipoDoDocumento() {
		return InternacaoDocumento.class;
	}

	@Override
	public Long idDe(Internacao entidade) {
		return entidade.getId();
	}

	@Override
	public void definirId(Internacao entidade, Long id) {
		entidade.setId(id);
	}

	@Override
	public InternacaoDocumento paraDocumento(Internacao i) {
		return new InternacaoDocumento(
				i.getId(),
				i.getPaciente().getId(),
				i.getProfissional().getId(),
				i.getQuarto().getId(),
				i.getDataEntrada(),
				i.getDataPrevistaAlta(),
				i.getDataEfetivaAlta(),
				i.getObservacoes());
	}

	@Override
	public Internacao paraEntidade(InternacaoDocumento d) {
		Paciente paciente = resolvedor.paciente(d.pacienteId());
		ProfissionalSaude profissional = resolvedor.profissional(d.profissionalId());
		Quarto quarto = resolvedor.quarto(d.quartoId());

		Internacao internacao = instanciarSemEfeitos();
		Hidratador.definirCampo(internacao, "id", d.id());
		Hidratador.definirCampo(internacao, "paciente", paciente);
		Hidratador.definirCampo(internacao, "profissional", profissional);
		Hidratador.definirCampo(internacao, "quarto", quarto);
		Hidratador.definirCampo(internacao, "dataEntrada", d.dataEntrada());
		Hidratador.definirCampo(internacao, "dataPrevistaAlta", d.dataPrevistaAlta());
		Hidratador.definirCampo(internacao, "dataEfetivaAlta", d.dataEfetivaAlta());
		Hidratador.definirCampo(internacao, "observacoes", d.observacoes());

		// Religa a internação ao grafo do paciente, como faria o construtor.
		if (paciente != null) {
			paciente.vincularInternacao(internacao);
		}
		return internacao;
	}

	/**
	 * Cria uma internação de apoio para servir de molde à reidratação. Usa agregados
	 * descartáveis, de modo que a ocupação de vaga e a vinculação ocorram apenas
	 * sobre eles; os campos reais são aplicados em seguida.
	 */
	private Internacao instanciarSemEfeitos() {
		Paciente pacienteApoio = new Paciente("apoio", "00000000000", LocalDate.of(2000, 1, 1), null, null, null);
		ProfissionalSaude profissionalApoio = new ClinicoGeral("apoio", "APOIO", null, null);
		Quarto quartoApoio = new Quarto(1, 0, 1, TipoQuarto.INDIVIDUAL);
		return new Internacao(pacienteApoio, profissionalApoio, quartoApoio, LocalDate.of(2000, 1, 1), null, null);
	}
}
