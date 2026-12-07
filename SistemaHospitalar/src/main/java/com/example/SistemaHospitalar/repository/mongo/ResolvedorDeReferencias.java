package com.example.SistemaHospitalar.repository.mongo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.data.mongodb.core.MongoTemplate;

import com.example.SistemaHospitalar.model.Paciente;
import com.example.SistemaHospitalar.model.Quarto;
import com.example.SistemaHospitalar.model.SalaCirurgica;
import com.example.SistemaHospitalar.model.profissional.ProfissionalSaude;

/**
 * Resolve, ao carregar internações e atendimentos, as referências a paciente,
 * profissional, quarto e sala para as mesmas instâncias já reconstruídas. Mantém
 * um cache por tipo e id para que o grafo recarregado seja coerente: o paciente
 * referenciado por um atendimento é o mesmo objeto devolvido pelo repositório de
 * pacientes, de modo que as regras de disponibilidade (que olham as listas dentro
 * do próprio paciente) voltem a funcionar após um reinício.
 */
class ResolvedorDeReferencias {

	private final MongoTemplate mongoTemplate;
	private final PacienteMapeador pacienteMapeador = new PacienteMapeador();
	private final ProfissionalMapeador profissionalMapeador = new ProfissionalMapeador();
	private final QuartoMapeador quartoMapeador = new QuartoMapeador();
	private final SalaCirurgicaMapeador salaMapeador = new SalaCirurgicaMapeador();

	private final Map<Long, Paciente> pacientes = new ConcurrentHashMap<>();
	private final Map<Long, ProfissionalSaude> profissionais = new ConcurrentHashMap<>();
	private final Map<Long, Quarto> quartos = new ConcurrentHashMap<>();
	private final Map<Long, SalaCirurgica> salas = new ConcurrentHashMap<>();

	ResolvedorDeReferencias(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	Paciente paciente(Long id) {
		if (id == null) {
			return null;
		}
		return pacientes.computeIfAbsent(id, chave -> {
			PacienteDocumento doc = mongoTemplate.findById(chave, PacienteDocumento.class);
			return doc == null ? null : pacienteMapeador.paraEntidade(doc);
		});
	}

	ProfissionalSaude profissional(Long id) {
		if (id == null) {
			return null;
		}
		return profissionais.computeIfAbsent(id, chave -> {
			ProfissionalDocumento doc = mongoTemplate.findById(chave, ProfissionalDocumento.class);
			return doc == null ? null : profissionalMapeador.paraEntidade(doc);
		});
	}

	Quarto quarto(Long id) {
		if (id == null) {
			return null;
		}
		return quartos.computeIfAbsent(id, chave -> {
			QuartoDocumento doc = mongoTemplate.findById(chave, QuartoDocumento.class);
			return doc == null ? null : quartoMapeador.paraEntidade(doc);
		});
	}

	SalaCirurgica sala(Long id) {
		if (id == null) {
			return null;
		}
		return salas.computeIfAbsent(id, chave -> {
			SalaCirurgicaDocumento doc = mongoTemplate.findById(chave, SalaCirurgicaDocumento.class);
			return doc == null ? null : salaMapeador.paraEntidade(doc);
		});
	}
}
