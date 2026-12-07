package com.example.SistemaHospitalar.repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Armazenamento em memória: guarda as entidades em um {@link ConcurrentHashMap}
 * indexado por {@code Long} e gera identificadores sequenciais com
 * {@link AtomicLong} quando a entidade ainda não possui id.
 *
 * <p>É a estratégia padrão usada nos testes (que instanciam os repositórios
 * diretamente) e no perfil que não ativa o MongoDB. As entidades são guardadas
 * por referência, de modo que a mesma instância salva é devolvida na busca.
 *
 * @param <T> tipo da entidade (agregado) armazenada
 */
final class ArmazenamentoEmMemoria<T> implements ArmazenamentoDeDados<T> {

	private final ConcurrentMap<Long, T> dados = new ConcurrentHashMap<>();
	private final AtomicLong sequencia = new AtomicLong();
	private final Function<T, Long> getId;
	private final BiConsumer<T, Long> setId;

	ArmazenamentoEmMemoria(Function<T, Long> getId, BiConsumer<T, Long> setId) {
		this.getId = getId;
		this.setId = setId;
	}

	@Override
	public T salvar(T entidade) {
		Long id = getId.apply(entidade);
		if (id == null) {
			id = sequencia.incrementAndGet();
			setId.accept(entidade, id);
		}
		dados.put(id, entidade);
		return entidade;
	}

	@Override
	public Optional<T> buscarPorId(Long id) {
		return Optional.ofNullable(dados.get(id));
	}

	@Override
	public List<T> listarTodos() {
		return List.copyOf(dados.values());
	}

	@Override
	public boolean remover(Long id) {
		return dados.remove(id) != null;
	}
}
