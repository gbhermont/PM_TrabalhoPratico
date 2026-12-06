package com.example.SistemaHospitalar.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.SistemaHospitalar.dto.IndicadorQuartosResponse;
import com.example.SistemaHospitalar.dto.TipoAtendimento;
import com.example.SistemaHospitalar.exception.GlobalExceptionHandler;
import com.example.SistemaHospitalar.exception.RegraDeNegocioException;
import com.example.SistemaHospitalar.service.IndicadorService;

@ExtendWith(MockitoExtension.class)
class IndicadorControllerTest {

	@Mock
	private IndicadorService service;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		GlobalExceptionHandler handler = new GlobalExceptionHandler(
				Clock.fixed(Instant.parse("2026-11-09T15:00:00Z"), ZoneOffset.UTC));
		mockMvc = MockMvcBuilders.standaloneSetup(new IndicadorController(service))
				.setControllerAdvice(handler)
				.build();
	}

	@Test
	void consultasRealizadasRetorna200ComTotal() throws Exception {
		when(service.consultasRealizadasNoPeriodo(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
				.thenReturn(7L);

		mockMvc.perform(get("/indicadores/consultas-realizadas")
						.param("inicio", "2026-11-01").param("fim", "2026-11-30"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.total").value(7));
	}

	@Test
	void consultasRealizadasComDataInvalidaRetorna400() throws Exception {
		mockMvc.perform(get("/indicadores/consultas-realizadas")
						.param("inicio", "ontem").param("fim", "2026-11-30"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void consultasRealizadasPeriodoInvertidoRetorna400() throws Exception {
		when(service.consultasRealizadasNoPeriodo(any(), any()))
				.thenThrow(new RegraDeNegocioException("A data final não pode ser anterior à data inicial."));

		mockMvc.perform(get("/indicadores/consultas-realizadas")
						.param("inicio", "2026-11-30").param("fim", "2026-11-01"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void atendimentosPorModalidadeRetorna200() throws Exception {
		Map<TipoAtendimento, Long> mapa = new LinkedHashMap<>();
		mapa.put(TipoAtendimento.ROTINA, 2L);
		mapa.put(TipoAtendimento.EMERGENCIA, 1L);
		when(service.atendimentosPorModalidade()).thenReturn(mapa);

		mockMvc.perform(get("/indicadores/atendimentos-por-modalidade"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ROTINA").value(2))
				.andExpect(jsonPath("$.EMERGENCIA").value(1));
	}

	@Test
	void quartosRetorna200() throws Exception {
		when(service.ocupacaoQuartos()).thenReturn(new IndicadorQuartosResponse(3, 2));

		mockMvc.perform(get("/indicadores/quartos"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.disponiveis").value(3))
				.andExpect(jsonPath("$.ocupados").value(2));
	}

	@Test
	void atendimentosPorProfissionalRetorna200() throws Exception {
		Map<String, Long> mapa = new LinkedHashMap<>();
		mapa.put("Dr. Clínico", 2L);
		mapa.put("Dra. Cardio", 1L);
		when(service.atendimentosPorProfissional()).thenReturn(mapa);

		mockMvc.perform(get("/indicadores/atendimentos-por-profissional"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$['Dr. Clínico']").value(2))
				.andExpect(jsonPath("$['Dra. Cardio']").value(1));
	}
}
