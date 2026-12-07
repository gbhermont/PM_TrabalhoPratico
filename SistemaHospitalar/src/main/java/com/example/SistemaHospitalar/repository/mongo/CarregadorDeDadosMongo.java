package com.example.SistemaHospitalar.repository.mongo;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import com.example.SistemaHospitalar.model.Internacao;
import com.example.SistemaHospitalar.model.Paciente;
import com.example.SistemaHospitalar.model.Quarto;
import com.example.SistemaHospitalar.model.SalaCirurgica;
import com.example.SistemaHospitalar.model.atendimento.Atendimento;
import com.example.SistemaHospitalar.model.profissional.ProfissionalSaude;

/**
 * Reconstrói, uma vez na inicialização, o grafo de objetos a partir do MongoDB e
 * semeia os mapas de identidade dos armazenamentos. A ordem importa: primeiro os
 * agregados independentes (paciente, profissional, quarto, sala), resolvidos pelo
 * {@link ResolvedorDeReferencias} para que fiquem cacheados como instâncias
 * compartilhadas; depois internações e atendimentos, que são religados a essas
 * mesmas instâncias ao serem carregados.
 */
@Component
@Profile("mongo")
class CarregadorDeDadosMongo implements ApplicationRunner {

	private final MongoTemplate mongoTemplate;
	private final ResolvedorDeReferencias resolvedor;
	private final ArmazenamentoMongo<Paciente, PacienteDocumento> pacientes;
	private final ArmazenamentoMongo<ProfissionalSaude, ProfissionalDocumento> profissionais;
	private final ArmazenamentoMongo<Quarto, QuartoDocumento> quartos;
	private final ArmazenamentoMongo<SalaCirurgica, SalaCirurgicaDocumento> salas;
	private final ArmazenamentoMongo<Internacao, InternacaoDocumento> internacoes;
	private final ArmazenamentoMongo<Atendimento, AtendimentoDocumento> atendimentos;

	CarregadorDeDadosMongo(MongoTemplate mongoTemplate,
			ConfiguracaoArmazenamentoMongo configuracao,
			ArmazenamentoMongo<Paciente, PacienteDocumento> pacientes,
			ArmazenamentoMongo<ProfissionalSaude, ProfissionalDocumento> profissionais,
			ArmazenamentoMongo<Quarto, QuartoDocumento> quartos,
			ArmazenamentoMongo<SalaCirurgica, SalaCirurgicaDocumento> salas,
			ArmazenamentoMongo<Internacao, InternacaoDocumento> internacoes,
			ArmazenamentoMongo<Atendimento, AtendimentoDocumento> atendimentos) {
		this.mongoTemplate = mongoTemplate;
		this.resolvedor = configuracao.resolvedor();
		this.pacientes = pacientes;
		this.profissionais = profissionais;
		this.quartos = quartos;
		this.salas = salas;
		this.internacoes = internacoes;
		this.atendimentos = atendimentos;
	}

	@Override
	public void run(ApplicationArguments args) {
		// Agregados independentes: resolvidos (e cacheados) como instâncias compartilhadas.
		for (PacienteDocumento d : mongoTemplate.findAll(PacienteDocumento.class)) {
			pacientes.registrar(d.id(), resolvedor.paciente(d.id()));
		}
		for (ProfissionalDocumento d : mongoTemplate.findAll(ProfissionalDocumento.class)) {
			profissionais.registrar(d.id(), resolvedor.profissional(d.id()));
		}
		for (QuartoDocumento d : mongoTemplate.findAll(QuartoDocumento.class)) {
			quartos.registrar(d.id(), resolvedor.quarto(d.id()));
		}
		for (SalaCirurgicaDocumento d : mongoTemplate.findAll(SalaCirurgicaDocumento.class)) {
			salas.registrar(d.id(), resolvedor.sala(d.id()));
		}

		// Dependem dos anteriores; ao carregar, religam-se às instâncias compartilhadas.
		AtendimentoMapeador atendimentoMapeador = new AtendimentoMapeador(resolvedor);
		for (AtendimentoDocumento d : mongoTemplate.findAll(AtendimentoDocumento.class)) {
			atendimentos.registrar(d.id(), atendimentoMapeador.paraEntidade(d));
		}
		InternacaoMapeador internacaoMapeador = new InternacaoMapeador(resolvedor);
		for (InternacaoDocumento d : mongoTemplate.findAll(InternacaoDocumento.class)) {
			internacoes.registrar(d.id(), internacaoMapeador.paraEntidade(d));
		}
	}
}
