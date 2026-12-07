package com.example.SistemaHospitalar.repository;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.example.SistemaHospitalar.model.Internacao;
import com.example.SistemaHospitalar.model.Paciente;

@Repository
public class InternacaoRepository extends RepositorioEmMemoria<Internacao> {

	/** Construtor usado nos testes: armazenamento em memória. */
	public InternacaoRepository() {
		super(Internacao::getId, Internacao::setId);
	}

	/** Construtor usado pelo Spring: MongoDB no perfil {@code mongo}, memória caso contrário. */
	@Autowired
	public InternacaoRepository(ObjectProvider<ArmazenamentoDeDados<Internacao>> armazenamento) {
		super(armazenamento.getIfAvailable(() -> new ArmazenamentoEmMemoria<>(Internacao::getId, Internacao::setId)));
	}

	public List<Internacao> listarPorPaciente(Paciente paciente) {
		return listarTodos().stream()
				.filter(i -> i.getPaciente().equals(paciente))
				.toList();
	}
}
