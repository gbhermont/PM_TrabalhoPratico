package com.example.SistemaHospitalar.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

class FiltrosTest {

	@Test
	void filtraEOrdena() {
		List<Integer> origem = List.of(5, 2, 8, 1, 9, 4);

		List<Integer> resultado = Filtros.filtrar(origem, n -> n % 2 == 0, Comparator.naturalOrder());

		assertThat(resultado).containsExactly(2, 4, 8);
	}

	@Test
	void predicadoNuloIncluiTodos() {
		List<Integer> origem = List.of(3, 1, 2);

		assertThat(Filtros.filtrar(origem, null, Comparator.naturalOrder())).containsExactly(1, 2, 3);
	}

	@Test
	void comparadorNuloPreservaOrdemDeOrigem() {
		List<Integer> origem = List.of(3, 1, 2);

		assertThat(Filtros.filtrar(origem, null, null)).containsExactly(3, 1, 2);
	}

	@Test
	void origemNulaRetornaListaVazia() {
		assertThat(Filtros.filtrar(null, n -> true, null)).isEmpty();
	}

	@Test
	void composicaoComAndAplicaTodosOsPredicados() {
		List<Integer> origem = List.of(1, 2, 3, 4, 5, 6, 10, 12);
		Predicate<Integer> filtro = Filtros.<Integer>aceitarTodos()
				.and(n -> n % 2 == 0)
				.and(n -> n > 3);

		assertThat(Filtros.filtrar(origem, filtro, Comparator.naturalOrder()))
				.containsExactly(4, 6, 10, 12);
	}
}
