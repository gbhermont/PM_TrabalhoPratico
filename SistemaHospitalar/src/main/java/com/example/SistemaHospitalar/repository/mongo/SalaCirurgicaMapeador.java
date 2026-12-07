package com.example.SistemaHospitalar.repository.mongo;

import com.example.SistemaHospitalar.model.SalaCirurgica;

/** Converte {@link SalaCirurgica} para {@link SalaCirurgicaDocumento} e vice-versa. */
class SalaCirurgicaMapeador implements MapeadorMongo<SalaCirurgica, SalaCirurgicaDocumento> {

	@Override
	public String nomeDaSequencia() {
		return "salas";
	}

	@Override
	public Class<SalaCirurgicaDocumento> tipoDoDocumento() {
		return SalaCirurgicaDocumento.class;
	}

	@Override
	public Long idDe(SalaCirurgica entidade) {
		return entidade.getId();
	}

	@Override
	public void definirId(SalaCirurgica entidade, Long id) {
		entidade.setId(id);
	}

	@Override
	public SalaCirurgicaDocumento paraDocumento(SalaCirurgica s) {
		return new SalaCirurgicaDocumento(s.getId(), s.getNumero(), s.getAndar(), s.getAreaCirurgica());
	}

	@Override
	public SalaCirurgica paraEntidade(SalaCirurgicaDocumento d) {
		SalaCirurgica sala = new SalaCirurgica(d.numero(), d.andar(), d.areaCirurgica());
		sala.setId(d.id());
		return sala;
	}
}
