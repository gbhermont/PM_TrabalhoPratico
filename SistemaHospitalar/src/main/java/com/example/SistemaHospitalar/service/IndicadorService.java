package com.example.SistemaHospitalar.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.SistemaHospitalar.dto.IndicadorQuartosResponse;
import com.example.SistemaHospitalar.dto.TipoAtendimento;
import com.example.SistemaHospitalar.exception.RegraDeNegocioException;
import com.example.SistemaHospitalar.model.Quarto;
import com.example.SistemaHospitalar.model.atendimento.Atendimento;
import com.example.SistemaHospitalar.model.atendimento.Consulta;
import com.example.SistemaHospitalar.model.enums.SituacaoConsulta;
import com.example.SistemaHospitalar.model.enums.SituacaoQuarto;
import com.example.SistemaHospitalar.repository.AtendimentoRepository;
import com.example.SistemaHospitalar.repository.QuartoRepository;

/**
 * Indicadores gerenciais (item 17). Classifica os agregados com {@link Function}
 * e agrega com {@link Collectors#groupingBy} / {@link Collectors#counting}.
 * <p>
 * Uma consulta é considerada <b>realizada</b> quando sua situação é
 * {@link SituacaoConsulta#CONCLUIDA}.
 */
@Service
public class IndicadorService {

	private final AtendimentoRepository atendimentoRepository;
	private final QuartoRepository quartoRepository;

	public IndicadorService(AtendimentoRepository atendimentoRepository, QuartoRepository quartoRepository) {
		this.atendimentoRepository = atendimentoRepository;
		this.quartoRepository = quartoRepository;
	}

	/**
	 * Total de consultas realizadas (situação CONCLUIDA) cuja data está dentro do
	 * intervalo {@code [inicio, fim]}, inclusivo. Emergências e procedimentos não
	 * entram: o indicador é de consultas (rotina e especializada).
	 */
	public long consultasRealizadasNoPeriodo(LocalDate inicio, LocalDate fim) {
		if (inicio == null || fim == null) {
			throw new RegraDeNegocioException("Informe as datas de início e fim do período.");
		}
		if (fim.isBefore(inicio)) {
			throw new RegraDeNegocioException("A data final não pode ser anterior à data inicial.");
		}
		return atendimentoRepository.listarTodos().stream()
				.filter(Consulta.class::isInstance)
				.map(Consulta.class::cast)
				.filter(c -> c.getSituacao() == SituacaoConsulta.CONCLUIDA)
				.filter(c -> !c.getData().isBefore(inicio) && !c.getData().isAfter(fim))
				.count();
	}

	/** Quantidade de atendimentos agrupados por modalidade. */
	public Map<TipoAtendimento, Long> atendimentosPorModalidade() {
		Function<Atendimento, TipoAtendimento> classificador = AtendimentoService::tipoDe;
		return atendimentoRepository.listarTodos().stream()
				.collect(Collectors.groupingBy(classificador, Collectors.counting()));
	}

	/** Contagem de quartos disponíveis e ocupados. */
	public IndicadorQuartosResponse ocupacaoQuartos() {
		Map<SituacaoQuarto, Long> porSituacao = quartoRepository.listarTodos().stream()
				.collect(Collectors.groupingBy(Quarto::getSituacao, Collectors.counting()));
		return new IndicadorQuartosResponse(
				porSituacao.getOrDefault(SituacaoQuarto.DISPONIVEL, 0L),
				porSituacao.getOrDefault(SituacaoQuarto.OCUPADO, 0L));
	}

	/**
	 * Quantidade de atendimentos por profissional responsável, identificado pelo
	 * nome. Emergências que ainda não têm médico (profissional nulo) são ignoradas.
	 * A ordem de iteração do mapa é estável (nome do profissional).
	 */
	public Map<String, Long> atendimentosPorProfissional() {
		Predicate<Atendimento> comProfissional = a -> a.getProfissional() != null;
		Function<Atendimento, String> porNome = a -> a.getProfissional().getNome();
		return atendimentoRepository.listarTodos().stream()
				.filter(comProfissional)
				.collect(Collectors.groupingBy(porNome, LinkedHashMap::new, Collectors.counting()));
	}
}
