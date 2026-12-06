package com.example.SistemaHospitalar.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.SistemaHospitalar.dto.SalaRequest;
import com.example.SistemaHospitalar.dto.SalaResponse;
import com.example.SistemaHospitalar.exception.RecursoNaoEncontradoException;
import com.example.SistemaHospitalar.exception.RegraDeNegocioException;
import com.example.SistemaHospitalar.model.SalaCirurgica;
import com.example.SistemaHospitalar.model.enums.Especialidade;
import com.example.SistemaHospitalar.repository.SalaCirurgicaRepository;

@Service
public class SalaCirurgicaService {

	private final SalaCirurgicaRepository salaRepository;

	public SalaCirurgicaService(SalaCirurgicaRepository salaRepository) {
		this.salaRepository = salaRepository;
	}

	public SalaResponse criar(SalaRequest request) {
		exigirNumeroUnico(request.numero(), null);
		SalaCirurgica sala = new SalaCirurgica(request.numero(), request.andar(), request.areaCirurgica());
		return paraResponse(salaRepository.salvar(sala));
	}

	public List<SalaResponse> listar(Especialidade area) {
		return salaRepository.listarTodos().stream()
				.filter(s -> area == null || s.getAreaCirurgica() == area)
				.map(this::paraResponse)
				.toList();
	}

	public SalaResponse buscar(Long id) {
		return paraResponse(exigirSala(id));
	}

	public SalaResponse atualizar(Long id, SalaRequest request) {
		exigirSala(id);
		exigirNumeroUnico(request.numero(), id);
		SalaCirurgica atualizada = new SalaCirurgica(request.numero(), request.andar(), request.areaCirurgica());
		atualizada.setId(id);
		return paraResponse(salaRepository.salvar(atualizada));
	}

	public void remover(Long id) {
		SalaCirurgica sala = exigirSala(id);
		boolean possuiProcedimentoAtivo = sala.getProcedimentos().stream()
				.anyMatch(p -> p.estaAtivo());
		if (possuiProcedimentoAtivo) {
			throw new RegraDeNegocioException("Não é possível remover uma sala com procedimentos agendados.");
		}
		salaRepository.remover(id);
	}

	private void exigirNumeroUnico(int numero, Long idIgnorado) {
		boolean duplicado = salaRepository.listarTodos().stream()
				.anyMatch(s -> s.getNumero() == numero && !s.getId().equals(idIgnorado));
		if (duplicado) {
			throw new RegraDeNegocioException("Já existe uma sala com o número " + numero + ".");
		}
	}

	private SalaCirurgica exigirSala(Long id) {
		return salaRepository.buscarPorId(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Sala " + id + " não encontrada"));
	}

	private SalaResponse paraResponse(SalaCirurgica s) {
		return new SalaResponse(s.getId(), s.getNumero(), s.getAndar(), s.getAreaCirurgica());
	}
}
