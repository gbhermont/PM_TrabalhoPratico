package com.example.SistemaHospitalar.repository.mongo;

/**
 * Converte entre uma entidade de domínio {@code T} e o seu documento de
 * persistência {@code D}. Cada agregado fornece a sua implementação, pois a
 * reconstrução das entidades ricas (campos finais, herança, grafos entre
 * agregados) não pode ser genérica.
 *
 * @param <T> tipo da entidade de domínio
 * @param <D> tipo do documento persistido
 */
interface MapeadorMongo<T, D> {

	/** Nome da sequência usada para gerar ids desta entidade. */
	String nomeDaSequencia();

	/** Classe do documento persistido (coleção). */
	Class<D> tipoDoDocumento();

	/** Id atual da entidade, ou {@code null} se ainda não foi persistida. */
	Long idDe(T entidade);

	/** Define o id na entidade após gerar a sequência. */
	void definirId(T entidade, Long id);

	/** Converte a entidade de domínio no documento a ser gravado. */
	D paraDocumento(T entidade);

	/** Reconstrói a entidade de domínio a partir do documento carregado. */
	T paraEntidade(D documento);
}
