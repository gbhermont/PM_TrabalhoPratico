package com.example.SistemaHospitalar.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import com.example.SistemaHospitalar.exception.AtendimentoIndisponivelException;
import com.example.SistemaHospitalar.exception.ProfissionalIncompativelException;
import com.example.SistemaHospitalar.exception.RegraDeNegocioException;
import com.example.SistemaHospitalar.model.atendimento.ProcedimentoCirurgico;
import com.example.SistemaHospitalar.model.enums.Especialidade;
import com.example.SistemaHospitalar.model.enums.TipoCirurgia;
import com.example.SistemaHospitalar.model.profissional.Cirurgiao;

/**
 * Regras da sala cirúrgica (itens 10 e 11): a sala não pode ser usada por dois
 * procedimentos ativos no mesmo período, e o cirurgião precisa estar habilitado
 * para a área da sala.
 */
class SalaCirurgicaTest {

	private final LocalDate data = LocalDate.of(2026, 10, 20);
	private final LocalTime horario = LocalTime.of(13, 0);

	private Paciente paciente() {
		return new Paciente("Ana Souza", "12345678901", LocalDate.of(1990, 1, 1), null, null, null);
	}

	private Cirurgiao cirurgiao(Especialidade area) {
		return new Cirurgiao("Dr. Cirurgia", "CRM-" + area.name(), null, null, area);
	}

	private ProcedimentoCirurgico procedimento(Cirurgiao c, SalaCirurgica sala, LocalTime h) {
		return new ProcedimentoCirurgico(paciente(), c, data, h,
				"Apendicectomia", TipoCirurgia.ELETIVA, null, sala);
	}

	@Test
	void salaExigeNumeroPositivoEArea() {
		assertThrows(RegraDeNegocioException.class, () -> new SalaCirurgica(0, 1, Especialidade.CIRURGIA_GERAL));
		assertThrows(RegraDeNegocioException.class, () -> new SalaCirurgica(1, -1, Especialidade.CIRURGIA_GERAL));
		assertThrows(RegraDeNegocioException.class, () -> new SalaCirurgica(1, 1, null));
	}

	@Test
	void salaLivreAceitaProcedimentoEFicaOcupada() {
		SalaCirurgica sala = new SalaCirurgica(1, 2, Especialidade.CIRURGIA_GERAL);
		assertTrue(sala.estaDisponivel(data, horario));

		procedimento(cirurgiao(Especialidade.CIRURGIA_GERAL), sala, horario);

		assertFalse(sala.estaDisponivel(data, horario));
		assertEquals(1, sala.getProcedimentos().size());
	}

	@Test
	void doisProcedimentosNaMesmaSalaEHorarioFalha() {
		SalaCirurgica sala = new SalaCirurgica(1, 2, Especialidade.CIRURGIA_GERAL);
		procedimento(cirurgiao(Especialidade.CIRURGIA_GERAL), sala, horario);

		assertThrows(AtendimentoIndisponivelException.class,
				() -> procedimento(cirurgiao(Especialidade.CIRURGIA_GERAL), sala, horario));
	}

	@Test
	void mesmaSalaEmHorarioDiferentePassa() {
		SalaCirurgica sala = new SalaCirurgica(1, 2, Especialidade.CIRURGIA_GERAL);
		Cirurgiao c = cirurgiao(Especialidade.CIRURGIA_GERAL);
		procedimento(c, sala, horario);

		assertDoesNotThrow(() -> procedimento(c, sala, LocalTime.of(15, 0)));
	}

	@Test
	void cirurgiaoHabilitadoParaAreaDaSalaPassa() {
		SalaCirurgica sala = new SalaCirurgica(1, 2, Especialidade.ORTOPEDIA);
		assertDoesNotThrow(() -> procedimento(cirurgiao(Especialidade.ORTOPEDIA), sala, horario));
	}

	@Test
	void cirurgiaoNaoHabilitadoParaAreaDaSalaFalha() {
		SalaCirurgica sala = new SalaCirurgica(1, 2, Especialidade.ORTOPEDIA);
		assertThrows(ProfissionalIncompativelException.class,
				() -> procedimento(cirurgiao(Especialidade.CIRURGIA_GERAL), sala, horario));
	}
}
