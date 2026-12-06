package com.example.SistemaHospitalar.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.SistemaHospitalar.dto.IndicadorQuartosResponse;
import com.example.SistemaHospitalar.dto.TipoAtendimento;
import com.example.SistemaHospitalar.exception.RegraDeNegocioException;
import com.example.SistemaHospitalar.model.Paciente;
import com.example.SistemaHospitalar.model.Quarto;
import com.example.SistemaHospitalar.model.SalaCirurgica;
import com.example.SistemaHospitalar.model.atendimento.Atendimento;
import com.example.SistemaHospitalar.model.atendimento.AtendimentoEmergencia;
import com.example.SistemaHospitalar.model.atendimento.ConsultaEspecializada;
import com.example.SistemaHospitalar.model.atendimento.ConsultaRotina;
import com.example.SistemaHospitalar.model.atendimento.ProcedimentoCirurgico;
import com.example.SistemaHospitalar.model.enums.Especialidade;
import com.example.SistemaHospitalar.model.enums.Prioridade;
import com.example.SistemaHospitalar.model.enums.TipoCirurgia;
import com.example.SistemaHospitalar.model.enums.TipoQuarto;
import com.example.SistemaHospitalar.model.profissional.Cirurgiao;
import com.example.SistemaHospitalar.model.profissional.ClinicoGeral;
import com.example.SistemaHospitalar.model.profissional.Especialista;
import com.example.SistemaHospitalar.repository.AtendimentoRepository;
import com.example.SistemaHospitalar.repository.QuartoRepository;

@ExtendWith(MockitoExtension.class)
class IndicadorServiceTest {

	@Mock
	private AtendimentoRepository atendimentoRepository;
	@Mock
	private QuartoRepository quartoRepository;

	@InjectMocks
	private IndicadorService service;

	private Paciente paciente;
	private ClinicoGeral clinico;
	private Especialista cardiologista;
	private Cirurgiao cirurgiao;
	private SalaCirurgica sala;

	@BeforeEach
	void setUp() {
		paciente = new Paciente("Ana", "12345678901", LocalDate.of(1990, 1, 1), null, null, null);
		paciente.setId(1L);
		clinico = new ClinicoGeral("Dr. Clínico", "CRM-1", null, null);
		cardiologista = new Especialista("Dra. Cardio", "CRM-2", null, null, Especialidade.CARDIOLOGIA);
		cirurgiao = new Cirurgiao("Dr. Cirurgião", "CRM-3", null, null, Especialidade.CIRURGIA_GERAL);
		sala = new SalaCirurgica(1, 2, Especialidade.CIRURGIA_GERAL);
		sala.setId(5L);
	}

	private ConsultaRotina rotina(Long id, LocalDate data, LocalTime hora) {
		ConsultaRotina c = new ConsultaRotina(paciente, clinico, data, hora, "Check-up");
		c.setId(id);
		return c;
	}

	private void concluir(ConsultaRotina c) {
		c.confirmar();
		c.iniciarAtendimento();
		c.concluir();
	}

	// ---------- consultas realizadas no período ----------

	@Test
	void contaSomenteConsultasConcluidasDentroDoPeriodo() {
		ConsultaRotina concluidaDentro = rotina(1L, LocalDate.of(2026, 11, 10), LocalTime.of(9, 0));
		concluir(concluidaDentro);
		ConsultaRotina concluidaFora = rotina(2L, LocalDate.of(2026, 12, 1), LocalTime.of(9, 0));
		concluir(concluidaFora);
		ConsultaRotina agendadaDentro = rotina(3L, LocalDate.of(2026, 11, 11), LocalTime.of(10, 0));
		when(atendimentoRepository.listarTodos())
				.thenReturn(List.of(concluidaDentro, concluidaFora, agendadaDentro));

		long total = service.consultasRealizadasNoPeriodo(
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

		assertThat(total).isEqualTo(1);
	}

	@Test
	void periodoInvertidoFalha() {
		assertThatThrownBy(() -> service.consultasRealizadasNoPeriodo(
				LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1)))
				.isInstanceOf(RegraDeNegocioException.class);
	}

	@Test
	void periodoNuloFalha() {
		assertThatThrownBy(() -> service.consultasRealizadasNoPeriodo(null, LocalDate.of(2026, 11, 1)))
				.isInstanceOf(RegraDeNegocioException.class);
	}

	// ---------- atendimentos por modalidade ----------

	@Test
	void agrupaAtendimentosPorModalidade() {
		ConsultaRotina r1 = rotina(1L, LocalDate.of(2026, 11, 10), LocalTime.of(9, 0));
		ConsultaRotina r2 = rotina(2L, LocalDate.of(2026, 11, 10), LocalTime.of(10, 0));
		ConsultaEspecializada esp = new ConsultaEspecializada(paciente, cardiologista, Especialidade.CARDIOLOGIA,
				LocalDate.of(2026, 11, 10), LocalTime.of(11, 0), "Dor");
		esp.setId(3L);
		AtendimentoEmergencia emerg = new AtendimentoEmergencia(paciente, Prioridade.ALTA, "Queda",
				LocalDate.of(2026, 11, 10), LocalTime.of(12, 0));
		emerg.setId(4L);
		ProcedimentoCirurgico cir = new ProcedimentoCirurgico(paciente, cirurgiao, LocalDate.of(2026, 11, 10),
				LocalTime.of(13, 0), "Apendicectomia", TipoCirurgia.ELETIVA, null, sala);
		cir.setId(5L);
		when(atendimentoRepository.listarTodos()).thenReturn(List.of(r1, r2, esp, emerg, cir));

		Map<TipoAtendimento, Long> mapa = service.atendimentosPorModalidade();

		assertThat(mapa).containsEntry(TipoAtendimento.ROTINA, 2L)
				.containsEntry(TipoAtendimento.ESPECIALIZADA, 1L)
				.containsEntry(TipoAtendimento.EMERGENCIA, 1L)
				.containsEntry(TipoAtendimento.CIRURGICO, 1L);
	}

	// ---------- ocupação de quartos ----------

	@Test
	void contaQuartosDisponiveisEOcupados() {
		Quarto livre1 = new Quarto(101, 1, 2, TipoQuarto.ENFERMARIA);
		Quarto livre2 = new Quarto(102, 1, 1, TipoQuarto.INDIVIDUAL);
		Quarto ocupado = new Quarto(103, 1, 1, TipoQuarto.INDIVIDUAL);
		ocupado.ocuparVaga();
		when(quartoRepository.listarTodos()).thenReturn(List.of(livre1, livre2, ocupado));

		IndicadorQuartosResponse resp = service.ocupacaoQuartos();

		assertThat(resp.disponiveis()).isEqualTo(2);
		assertThat(resp.ocupados()).isEqualTo(1);
	}

	@Test
	void ocupacaoQuartosSemQuartosRetornaZeros() {
		when(quartoRepository.listarTodos()).thenReturn(List.of());

		IndicadorQuartosResponse resp = service.ocupacaoQuartos();

		assertThat(resp.disponiveis()).isZero();
		assertThat(resp.ocupados()).isZero();
	}

	// ---------- atendimentos por profissional ----------

	@Test
	void agrupaPorProfissionalIgnorandoEmergenciaSemMedico() {
		ConsultaRotina r1 = rotina(1L, LocalDate.of(2026, 11, 10), LocalTime.of(9, 0));
		ConsultaRotina r2 = rotina(2L, LocalDate.of(2026, 11, 10), LocalTime.of(10, 0));
		ConsultaEspecializada esp = new ConsultaEspecializada(paciente, cardiologista, Especialidade.CARDIOLOGIA,
				LocalDate.of(2026, 11, 10), LocalTime.of(11, 0), "Dor");
		esp.setId(3L);
		AtendimentoEmergencia semMedico = new AtendimentoEmergencia(paciente, Prioridade.ALTA, "Queda",
				LocalDate.of(2026, 11, 10), LocalTime.of(12, 0));
		semMedico.setId(4L);
		when(atendimentoRepository.listarTodos()).thenReturn(List.of(r1, r2, esp, semMedico));

		Map<String, Long> mapa = service.atendimentosPorProfissional();

		assertThat(mapa).containsEntry("Dr. Clínico", 2L).containsEntry("Dra. Cardio", 1L);
		assertThat(mapa).hasSize(2); // emergência sem médico não entra
	}

	@Test
	void porProfissionalSemAtendimentosRetornaMapaVazio() {
		lenient().when(atendimentoRepository.listarTodos()).thenReturn(List.of());

		assertThat(service.atendimentosPorProfissional()).isEmpty();
	}
}
