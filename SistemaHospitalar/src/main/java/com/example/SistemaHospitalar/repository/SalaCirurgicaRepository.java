package com.example.SistemaHospitalar.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.example.SistemaHospitalar.model.SalaCirurgica;
import com.example.SistemaHospitalar.model.enums.Especialidade;

@Repository
public class SalaCirurgicaRepository extends RepositorioEmMemoria<SalaCirurgica> {

	public SalaCirurgicaRepository() {
		super(SalaCirurgica::getId, SalaCirurgica::setId);
	}

	public List<SalaCirurgica> listarPorArea(Especialidade area) {
		return listarTodos().stream()
				.filter(s -> s.getAreaCirurgica() == area)
				.toList();
	}
}
