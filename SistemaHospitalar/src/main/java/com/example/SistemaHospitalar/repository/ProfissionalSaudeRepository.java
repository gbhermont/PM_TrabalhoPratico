package com.example.SistemaHospitalar.repository;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.example.SistemaHospitalar.model.enums.Especialidade;
import com.example.SistemaHospitalar.model.profissional.Especialista;
import com.example.SistemaHospitalar.model.profissional.ProfissionalSaude;

@Repository
public class ProfissionalSaudeRepository extends RepositorioEmMemoria<ProfissionalSaude> {

	/** Construtor usado nos testes: armazenamento em memória. */
	public ProfissionalSaudeRepository() {
		super(ProfissionalSaude::getId, ProfissionalSaude::setId);
	}

	/** Construtor usado pelo Spring: MongoDB no perfil {@code mongo}, memória caso contrário. */
	@Autowired
	public ProfissionalSaudeRepository(ObjectProvider<ArmazenamentoDeDados<ProfissionalSaude>> armazenamento) {
		super(armazenamento.getIfAvailable(
				() -> new ArmazenamentoEmMemoria<>(ProfissionalSaude::getId, ProfissionalSaude::setId)));
	}

	/** Especialistas que atuam na especialidade informada. */
	public List<ProfissionalSaude> listarPorEspecialidade(Especialidade especialidade) {
		return listarTodos().stream()
				.filter(Especialista.class::isInstance)
				.filter(p -> p.getEspecialidade() == especialidade)
				.toList();
	}
}
