package com.example.SistemaHospitalar.repository;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de armazenamento usado pelos repositórios. Permite trocar a estratégia
 * de persistência (em memória nos testes, MongoDB em produção) sem alterar os
 * repositórios, os serviços ou os controladores.
 *
 * @param <T> tipo da entidade (agregado) armazenada
 */
public interface ArmazenamentoDeDados<T> {

	/** Cria (gerando id, se ainda não houver) ou atualiza a entidade, sem duplicar. */
	T salvar(T entidade);

	Optional<T> buscarPorId(Long id);

	List<T> listarTodos();

	/** Remove pelo id; retorna {@code true} se havia uma entidade com esse id. */
	boolean remover(Long id);
}
