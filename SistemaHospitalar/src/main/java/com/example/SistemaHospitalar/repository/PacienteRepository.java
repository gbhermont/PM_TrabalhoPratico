package com.example.SistemaHospitalar.repository;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.example.SistemaHospitalar.model.Paciente;

@Repository
public class PacienteRepository extends RepositorioEmMemoria<Paciente> {

	/** Construtor usado nos testes: armazenamento em memória. */
	public PacienteRepository() {
		super(Paciente::getId, Paciente::setId);
	}

	/** Construtor usado pelo Spring: MongoDB no perfil {@code mongo}, memória caso contrário. */
	@Autowired
	public PacienteRepository(ObjectProvider<ArmazenamentoDeDados<Paciente>> armazenamento) {
		super(armazenamento.getIfAvailable(() -> new ArmazenamentoEmMemoria<>(Paciente::getId, Paciente::setId)));
	}
}
