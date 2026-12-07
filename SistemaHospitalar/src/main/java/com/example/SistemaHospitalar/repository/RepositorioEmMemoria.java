package com.example.SistemaHospitalar.repository;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Base dos repositórios. Delega o armazenamento a um {@link ArmazenamentoDeDados}:
 * por padrão usa a estratégia em memória (mantendo o comportamento histórico e os
 * testes que instanciam os repositórios com {@code new}); quando o perfil
 * {@code mongo} está ativo, o Spring injeta um armazenamento baseado no MongoDB.
 *
 * <p>O nome é mantido por compatibilidade com o código existente, mas a classe
 * passou a ser apenas a fachada sobre a estratégia de armazenamento escolhida.
 *
 * @param <T> tipo da entidade (agregado) armazenada
 */
abstract class RepositorioEmMemoria<T> {

	private final ArmazenamentoDeDados<T> armazenamento;

	/** Cria o repositório com armazenamento em memória (padrão usado nos testes). */
	protected RepositorioEmMemoria(Function<T, Long> getId, BiConsumer<T, Long> setId) {
		this(new ArmazenamentoEmMemoria<>(getId, setId));
	}

	/** Cria o repositório sobre um armazenamento específico (ex.: MongoDB). */
	protected RepositorioEmMemoria(ArmazenamentoDeDados<T> armazenamento) {
		this.armazenamento = armazenamento;
	}

	/** Cria (gerando id sequencial) ou atualiza a entidade, sem duplicar. */
	public T salvar(T entidade) {
		return armazenamento.salvar(entidade);
	}

	public Optional<T> buscarPorId(Long id) {
		return armazenamento.buscarPorId(id);
	}

	public List<T> listarTodos() {
		return armazenamento.listarTodos();
	}

	/** Remove pelo id; retorna {@code true} se havia uma entidade com esse id. */
	public boolean remover(Long id) {
		return armazenamento.remover(id);
	}
}
