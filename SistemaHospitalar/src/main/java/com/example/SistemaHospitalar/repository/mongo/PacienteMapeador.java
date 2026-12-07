package com.example.SistemaHospitalar.repository.mongo;

import com.example.SistemaHospitalar.model.Paciente;

/**
 * Converte {@link Paciente} para {@link PacienteDocumento} e vice-versa. Os
 * dados são restaurados pelo construtor público (que revalida) e os campos que
 * não entram no construtor (id) são aplicados em seguida.
 */
class PacienteMapeador implements MapeadorMongo<Paciente, PacienteDocumento> {

	@Override
	public String nomeDaSequencia() {
		return "pacientes";
	}

	@Override
	public Class<PacienteDocumento> tipoDoDocumento() {
		return PacienteDocumento.class;
	}

	@Override
	public Long idDe(Paciente entidade) {
		return entidade.getId();
	}

	@Override
	public void definirId(Paciente entidade, Long id) {
		entidade.setId(id);
	}

	@Override
	public PacienteDocumento paraDocumento(Paciente p) {
		return new PacienteDocumento(p.getId(), p.getNome(), p.getCpf(), p.getDataNascimento(),
				p.getTelefone(), p.getEndereco(), p.getEmail());
	}

	@Override
	public Paciente paraEntidade(PacienteDocumento d) {
		Paciente paciente = new Paciente(d.nome(), d.cpf(), d.dataNascimento(), d.telefone(),
				d.endereco(), d.email());
		paciente.setId(d.id());
		return paciente;
	}
}
