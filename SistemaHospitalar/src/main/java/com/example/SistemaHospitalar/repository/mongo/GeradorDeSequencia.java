package com.example.SistemaHospitalar.repository.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

/**
 * Gera identificadores {@code Long} sequenciais por coleção, imitando o
 * comportamento do armazenamento em memória (ids começando em 1). Os contadores
 * ficam na coleção {@code contadores}, um documento por sequência, e são
 * incrementados de forma atômica com {@code findAndModify}.
 */
@Component
class GeradorDeSequencia {

	private final MongoTemplate mongoTemplate;

	GeradorDeSequencia(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	/** Próximo valor da sequência informada; cria o contador em 1 na primeira chamada. */
	long proximo(String sequencia) {
		Contador contador = mongoTemplate.findAndModify(
				new Query(Criteria.where("_id").is(sequencia)),
				new Update().inc("valor", 1L),
				FindAndModifyOptions.options().returnNew(true).upsert(true),
				Contador.class);
		return contador == null ? 1L : contador.valor();
	}

	/** Documento de contador armazenado na coleção {@code contadores}. */
	@Document("contadores")
	private record Contador(@Id String id, long valor) {
	}
}
