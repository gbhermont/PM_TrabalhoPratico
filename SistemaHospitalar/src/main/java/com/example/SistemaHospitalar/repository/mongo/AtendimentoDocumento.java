package com.example.SistemaHospitalar.repository.mongo;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.example.SistemaHospitalar.dto.TipoAtendimento;
import com.example.SistemaHospitalar.model.enums.Especialidade;
import com.example.SistemaHospitalar.model.enums.Prioridade;
import com.example.SistemaHospitalar.model.enums.SituacaoConsulta;
import com.example.SistemaHospitalar.model.enums.StatusEmergencia;
import com.example.SistemaHospitalar.model.enums.StatusProcedimento;
import com.example.SistemaHospitalar.model.enums.TipoCirurgia;

/**
 * Representação persistida de qualquer modalidade de
 * {@link com.example.SistemaHospitalar.model.atendimento.Atendimento}. O campo
 * {@code tipo} discrimina a modalidade; os campos específicos ficam nulos quando
 * não se aplicam. Os agregados referenciados (paciente, profissional, sala) são
 * guardados por id e reanexados ao carregar.
 */
@Document("atendimentos")
record AtendimentoDocumento(
		@Id Long id,
		TipoAtendimento tipo,
		Long pacienteId,
		Long profissionalId,
		LocalDate data,
		LocalTime horario,
		String motivo,
		// Consulta (rotina e especializada)
		SituacaoConsulta situacao,
		String observacoesMedicas,
		Especialidade especialidade,
		// Emergência
		Prioridade prioridade,
		StatusEmergencia statusEmergencia,
		// Procedimento cirúrgico
		Long salaId,
		TipoCirurgia tipoCirurgia,
		StatusProcedimento statusProcedimento,
		String observacoesPreOperatorias,
		String observacoesPosOperatorias,
		LocalDate dataEfetiva,
		LocalTime horarioEfetivo) {
}
