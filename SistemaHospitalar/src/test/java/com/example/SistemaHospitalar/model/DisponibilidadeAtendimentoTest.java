package com.example.SistemaHospitalar.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import com.example.SistemaHospitalar.exception.AtendimentoIndisponivelException;
import com.example.SistemaHospitalar.model.atendimento.ConsultaRotina;
import com.example.SistemaHospitalar.model.profissional.ClinicoGeral;

/**
 * Regras de disponibilidade de horário (itens 9 e 12): o paciente e o
 * profissional não podem ter dois atendimentos ativos no mesmo período, e a
 * indisponibilidade é sinalizada com {@link AtendimentoIndisponivelException}.
 */
class DisponibilidadeAtendimentoTest {

	private final LocalDate data = LocalDate.of(2026, 10, 20);
	private final LocalTime horario = LocalTime.of(9, 0);

	private Paciente paciente() {
		return new Paciente("Ana Souza", "12345678901", LocalDate.of(1998, 3, 15), null, null, null);
	}

	private ClinicoGeral clinico(String registro) {
		return new ClinicoGeral("Dr. " + registro, registro, null, null);
	}

	@Test
	void pacienteComAtendimentoNoMesmoHorarioFicaIndisponivel() {
		Paciente ana = paciente();
		new ConsultaRotina(ana, clinico("CRM-1"), data, horario, "Rotina");

		assertFalse(ana.estaDisponivel(data, horario));
		assertTrue(ana.estaDisponivel(data, LocalTime.of(10, 0)));
	}

	@Test
	void segundoAtendimentoDoPacienteNoMesmoHorarioFalha() {
		Paciente ana = paciente();
		new ConsultaRotina(ana, clinico("CRM-1"), data, horario, "Rotina");

		// Outro clínico livre, mas o paciente já está ocupado nesse horário.
		assertThrows(AtendimentoIndisponivelException.class,
				() -> new ConsultaRotina(ana, clinico("CRM-2"), data, horario, "Outra"));
	}

	@Test
	void segundoAtendimentoDoProfissionalNoMesmoHorarioFalha() {
		ClinicoGeral clinico = clinico("CRM-1");
		new ConsultaRotina(paciente(), clinico, data, horario, "Rotina");

		assertThrows(AtendimentoIndisponivelException.class,
				() -> new ConsultaRotina(paciente(), clinico, data, horario, "Outra"));
	}

	@Test
	void atendimentoCanceladoLiberaOHorario() {
		Paciente ana = paciente();
		ClinicoGeral clinico = clinico("CRM-1");
		ConsultaRotina primeira = new ConsultaRotina(ana, clinico, data, horario, "Rotina");
		primeira.cancelar();

		assertTrue(ana.estaDisponivel(data, horario));
		assertDoesNotThrow(() -> new ConsultaRotina(ana, clinico, data, horario, "Reagendada"));
	}
}
