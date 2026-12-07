package com.example.SistemaHospitalar.repository;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.example.SistemaHospitalar.model.SalaCirurgica;
import com.example.SistemaHospitalar.model.enums.Especialidade;

@Repository
public class SalaCirurgicaRepository extends RepositorioEmMemoria<SalaCirurgica> {

	/** Construtor usado nos testes: armazenamento em memória. */
	public SalaCirurgicaRepository() {
		super(SalaCirurgica::getId, SalaCirurgica::setId);
	}

	/** Construtor usado pelo Spring: MongoDB no perfil {@code mongo}, memória caso contrário. */
	@Autowired
	public SalaCirurgicaRepository(ObjectProvider<ArmazenamentoDeDados<SalaCirurgica>> armazenamento) {
		super(armazenamento.getIfAvailable(
				() -> new ArmazenamentoEmMemoria<>(SalaCirurgica::getId, SalaCirurgica::setId)));
	}

	public List<SalaCirurgica> listarPorArea(Especialidade area) {
		return listarTodos().stream()
				.filter(s -> s.getAreaCirurgica() == area)
				.toList();
	}
}
