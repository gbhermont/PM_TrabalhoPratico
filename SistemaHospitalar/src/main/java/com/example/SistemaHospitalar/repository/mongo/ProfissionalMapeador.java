package com.example.SistemaHospitalar.repository.mongo;

import com.example.SistemaHospitalar.model.enums.Especialidade;
import com.example.SistemaHospitalar.model.profissional.Cirurgiao;
import com.example.SistemaHospitalar.model.profissional.ClinicoGeral;
import com.example.SistemaHospitalar.model.profissional.Especialista;
import com.example.SistemaHospitalar.model.profissional.ProfissionalSaude;

/**
 * Converte {@link ProfissionalSaude} (e suas subclasses) para
 * {@link ProfissionalDocumento} e vice-versa. A subclasse concreta é
 * reconstruída a partir da categoria gravada.
 */
class ProfissionalMapeador implements MapeadorMongo<ProfissionalSaude, ProfissionalDocumento> {

	@Override
	public String nomeDaSequencia() {
		return "profissionais";
	}

	@Override
	public Class<ProfissionalDocumento> tipoDoDocumento() {
		return ProfissionalDocumento.class;
	}

	@Override
	public Long idDe(ProfissionalSaude entidade) {
		return entidade.getId();
	}

	@Override
	public void definirId(ProfissionalSaude entidade, Long id) {
		entidade.setId(id);
	}

	@Override
	public ProfissionalDocumento paraDocumento(ProfissionalSaude p) {
		Especialidade especialidade = switch (p.getCategoria()) {
			case ESPECIALISTA, CIRURGIAO -> p.getEspecialidade();
			case CLINICO_GERAL -> null;
		};
		return new ProfissionalDocumento(p.getId(), p.getCategoria(), p.getNome(),
				p.getRegistroProfissional(), p.getTelefone(), p.getEmail(), especialidade);
	}

	@Override
	public ProfissionalSaude paraEntidade(ProfissionalDocumento d) {
		ProfissionalSaude profissional = switch (d.categoria()) {
			case CLINICO_GERAL -> new ClinicoGeral(d.nome(), d.registroProfissional(), d.telefone(), d.email());
			case ESPECIALISTA ->
				new Especialista(d.nome(), d.registroProfissional(), d.telefone(), d.email(), d.especialidade());
			case CIRURGIAO ->
				new Cirurgiao(d.nome(), d.registroProfissional(), d.telefone(), d.email(), d.especialidade());
		};
		profissional.setId(d.id());
		return profissional;
	}
}
