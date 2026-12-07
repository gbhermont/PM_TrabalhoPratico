package com.example.SistemaHospitalar.repository.mongo;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import com.example.SistemaHospitalar.repository.ArmazenamentoDeDados;

/**
 * Armazenamento MongoDB com escrita direta (write-through) e mapa de identidade.
 *
 * <p>O domínio depende de um grafo de objetos vivo e compartilhado: as regras de
 * disponibilidade olham as listas dentro do próprio paciente/profissional/sala, e
 * os serviços alteram as instâncias carregadas antes de salvá-las. Para preservar
 * esse comportamento após um reinício, este armazenamento mantém as instâncias
 * reconstruídas em um mapa por id (a fonte das leituras, como no armazenamento em
 * memória) e persiste cada alteração no MongoDB. O grafo é reconstruído uma única
 * vez na inicialização (ver {@code CarregadorDeDadosMongo}), que semeia este mapa
 * com as mesmas instâncias usadas pelos demais repositórios.
 *
 * @param <T> tipo da entidade de domínio
 * @param <D> tipo do documento persistido
 */
public class ArmazenamentoMongo<T, D> implements ArmazenamentoDeDados<T> {

	private final MongoTemplate mongoTemplate;
	private final GeradorDeSequencia gerador;
	private final MapeadorMongo<T, D> mapeador;
	private final ConcurrentMap<Long, T> instancias = new ConcurrentHashMap<>();

	ArmazenamentoMongo(MongoTemplate mongoTemplate, GeradorDeSequencia gerador, MapeadorMongo<T, D> mapeador) {
		this.mongoTemplate = mongoTemplate;
		this.gerador = gerador;
		this.mapeador = mapeador;
	}

	@Override
	public T salvar(T entidade) {
		Long id = mapeador.idDe(entidade);
		if (id == null) {
			id = gerador.proximo(mapeador.nomeDaSequencia());
			mapeador.definirId(entidade, id);
		}
		mongoTemplate.save(mapeador.paraDocumento(entidade));
		instancias.put(id, entidade);
		return entidade;
	}

	@Override
	public Optional<T> buscarPorId(Long id) {
		return Optional.ofNullable(instancias.get(id));
	}

	@Override
	public List<T> listarTodos() {
		return List.copyOf(instancias.values());
	}

	@Override
	public boolean remover(Long id) {
		mongoTemplate.remove(new Query(Criteria.where("_id").is(id)), mapeador.tipoDoDocumento());
		return instancias.remove(id) != null;
	}

	/** Semeia o mapa de identidade com uma instância já reconstruída (uso na carga inicial). */
	void registrar(Long id, T entidade) {
		instancias.put(id, entidade);
	}
}
