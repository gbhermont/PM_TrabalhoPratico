package com.example.SistemaHospitalar.repository.mongo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;

import com.example.SistemaHospitalar.model.Internacao;
import com.example.SistemaHospitalar.model.Paciente;
import com.example.SistemaHospitalar.model.Quarto;
import com.example.SistemaHospitalar.model.SalaCirurgica;
import com.example.SistemaHospitalar.model.atendimento.Atendimento;
import com.example.SistemaHospitalar.model.profissional.ProfissionalSaude;
import com.example.SistemaHospitalar.repository.ArmazenamentoDeDados;

/**
 * Publica os armazenamentos MongoDB como beans quando o perfil {@code mongo}
 * está ativo. Cada repositório recebe o armazenamento correspondente por injeção
 * (via {@code ObjectProvider}); sem este perfil, os repositórios continuam em
 * memória.
 *
 * <p>Um único {@link ResolvedorDeReferencias} é compartilhado pelos mapeadores de
 * internação e atendimento, de modo que o grafo recarregado aponte sempre para as
 * mesmas instâncias. O {@link CarregadorDeDadosMongo} usa estes beans para semear
 * os mapas de identidade na inicialização.
 */
@Configuration
@Profile("mongo")
public class ConfiguracaoArmazenamentoMongo {

	private final MongoTemplate mongoTemplate;
	private final GeradorDeSequencia gerador;
	private final ResolvedorDeReferencias resolvedor;

	public ConfiguracaoArmazenamentoMongo(MongoTemplate mongoTemplate, GeradorDeSequencia gerador) {
		this.mongoTemplate = mongoTemplate;
		this.gerador = gerador;
		this.resolvedor = new ResolvedorDeReferencias(mongoTemplate);
	}

	@Bean
	public ArmazenamentoMongo<Paciente, PacienteDocumento> armazenamentoPaciente() {
		return new ArmazenamentoMongo<>(mongoTemplate, gerador, new PacienteMapeador());
	}

	@Bean
	public ArmazenamentoMongo<ProfissionalSaude, ProfissionalDocumento> armazenamentoProfissional() {
		return new ArmazenamentoMongo<>(mongoTemplate, gerador, new ProfissionalMapeador());
	}

	@Bean
	public ArmazenamentoMongo<Quarto, QuartoDocumento> armazenamentoQuarto() {
		return new ArmazenamentoMongo<>(mongoTemplate, gerador, new QuartoMapeador());
	}

	@Bean
	public ArmazenamentoMongo<SalaCirurgica, SalaCirurgicaDocumento> armazenamentoSala() {
		return new ArmazenamentoMongo<>(mongoTemplate, gerador, new SalaCirurgicaMapeador());
	}

	@Bean
	public ArmazenamentoMongo<Internacao, InternacaoDocumento> armazenamentoInternacao() {
		return new ArmazenamentoMongo<>(mongoTemplate, gerador, new InternacaoMapeador(resolvedor));
	}

	@Bean
	public ArmazenamentoMongo<Atendimento, AtendimentoDocumento> armazenamentoAtendimento() {
		return new ArmazenamentoMongo<>(mongoTemplate, gerador, new AtendimentoMapeador(resolvedor));
	}

	/** Exposto para o carregador: resolve e cacheia as instâncias compartilhadas. */
	ResolvedorDeReferencias resolvedor() {
		return resolvedor;
	}
}
