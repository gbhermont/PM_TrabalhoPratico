package com.example.SistemaHospitalar.repository.mongo;

import com.example.SistemaHospitalar.model.Quarto;

/**
 * Converte {@link Quarto} para {@link QuartoDocumento} e vice-versa. Ao
 * recarregar, a ocupação é restaurada chamando {@code ocuparVaga()} tantas vezes
 * quantas forem as vagas ocupadas gravadas.
 */
class QuartoMapeador implements MapeadorMongo<Quarto, QuartoDocumento> {

	@Override
	public String nomeDaSequencia() {
		return "quartos";
	}

	@Override
	public Class<QuartoDocumento> tipoDoDocumento() {
		return QuartoDocumento.class;
	}

	@Override
	public Long idDe(Quarto entidade) {
		return entidade.getId();
	}

	@Override
	public void definirId(Quarto entidade, Long id) {
		entidade.setId(id);
	}

	@Override
	public QuartoDocumento paraDocumento(Quarto q) {
		return new QuartoDocumento(q.getId(), q.getNumero(), q.getAndar(), q.getCapacidadeMaxima(),
				q.getTipo(), q.getVagasOcupadas());
	}

	@Override
	public Quarto paraEntidade(QuartoDocumento d) {
		Quarto quarto = new Quarto(d.numero(), d.andar(), d.capacidadeMaxima(), d.tipo());
		quarto.setId(d.id());
		for (int i = 0; i < d.vagasOcupadas(); i++) {
			quarto.ocuparVaga();
		}
		return quarto;
	}
}
