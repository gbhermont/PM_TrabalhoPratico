package com.example.SistemaHospitalar.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.SistemaHospitalar.dto.SalaResponse;
import com.example.SistemaHospitalar.exception.GlobalExceptionHandler;
import com.example.SistemaHospitalar.exception.RecursoNaoEncontradoException;
import com.example.SistemaHospitalar.model.enums.Especialidade;
import com.example.SistemaHospitalar.service.SalaCirurgicaService;

@ExtendWith(MockitoExtension.class)
class SalaCirurgicaControllerTest {

	@Mock
	private SalaCirurgicaService service;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		GlobalExceptionHandler handler = new GlobalExceptionHandler(
				Clock.fixed(Instant.parse("2026-11-09T15:00:00Z"), ZoneOffset.UTC));
		mockMvc = MockMvcBuilders.standaloneSetup(new SalaCirurgicaController(service))
				.setControllerAdvice(handler)
				.build();
	}

	private SalaResponse resp() {
		return new SalaResponse(1L, 101, 2, Especialidade.CIRURGIA_GERAL);
	}

	@Test
	void postRetorna201ComLocation() throws Exception {
		when(service.criar(any())).thenReturn(resp());

		mockMvc.perform(post("/salas")
						.contentType("application/json")
						.content("{\"numero\":101,\"andar\":2,\"areaCirurgica\":\"CIRURGIA_GERAL\"}"))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/salas/1"))
				.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void postInvalidoRetorna400() throws Exception {
		mockMvc.perform(post("/salas")
						.contentType("application/json")
						.content("{\"andar\":2,\"areaCirurgica\":\"CIRURGIA_GERAL\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void getComFiltroRetorna200() throws Exception {
		when(service.listar(Especialidade.CIRURGIA_GERAL)).thenReturn(List.of(resp()));

		mockMvc.perform(get("/salas").param("areaCirurgica", "CIRURGIA_GERAL"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].numero").value(101));
	}

	@Test
	void getPorIdInexistenteRetorna404() throws Exception {
		when(service.buscar(99L)).thenThrow(new RecursoNaoEncontradoException("Sala 99 não encontrada"));

		mockMvc.perform(get("/salas/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void deleteRetorna204() throws Exception {
		mockMvc.perform(delete("/salas/1"))
				.andExpect(status().isNoContent());
	}

	@Test
	void deleteInexistenteRetorna404() throws Exception {
		doThrow(new RecursoNaoEncontradoException("Sala 99 não encontrada"))
				.when(service).remover(99L);

		mockMvc.perform(delete("/salas/99"))
				.andExpect(status().isNotFound());
	}

	@Test
	void getComAreaInvalidaRetorna400() throws Exception {
		mockMvc.perform(get("/salas").param("areaCirurgica", "INEXISTENTE"))
				.andExpect(status().isBadRequest());
	}
}
