package com.example.SistemaHospitalar.util;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Utilitário genérico de filtragem e ordenação de coleções. Centraliza o padrão
 * "filtrar por um predicado e ordenar por um comparador", de modo que os serviços
 * possam compor predicados com {@link Predicate#and(Predicate)} em vez de repetir
 * cadeias de {@code stream().filter(...).sorted(...)}.
 */
public final class Filtros {

	private Filtros() {
	}

	/**
	 * Filtra os elementos que satisfazem {@code predicado} e os ordena por
	 * {@code comparador}.
	 *
	 * @param origem     coleção de entrada (não é modificada); {@code null} é tratada como vazia
	 * @param predicado  condição de inclusão; {@code null} inclui todos os elementos
	 * @param comparador ordenação; {@code null} preserva a ordem de iteração da origem
	 * @return nova lista com os elementos selecionados, já ordenada
	 */
	public static <T> List<T> filtrar(Collection<T> origem, Predicate<T> predicado, Comparator<T> comparador) {
		if (origem == null) {
			return List.of();
		}
		Stream<T> stream = origem.stream();
		if (predicado != null) {
			stream = stream.filter(predicado);
		}
		if (comparador != null) {
			stream = stream.sorted(comparador);
		}
		return stream.toList();
	}

	/** Predicado que aceita qualquer elemento; ponto de partida para compor com {@code and}. */
	public static <T> Predicate<T> aceitarTodos() {
		return t -> true;
	}
}
