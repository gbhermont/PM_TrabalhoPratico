package com.example.SistemaHospitalar.repository.mongo;

import java.lang.reflect.Field;

/**
 * Sobrescreve campos de entidades de domínio a partir dos dados persistidos, sem
 * depender dos construtores para a reidratação. É usado pelos mapeadores das
 * entidades cujos construtores têm efeitos colaterais (validações de
 * disponibilidade, ocupação de vaga, religação de grafos): a entidade é criada
 * com valores de apoio descartáveis e, em seguida, seus campos reais são
 * aplicados aqui.
 *
 * <p>Só funciona com acesso por reflexão aos campos da própria aplicação (módulo
 * sem nome, no classpath), sem exigir flags de JVM. O domínio permanece sem
 * construtores ou setters criados apenas para o banco.
 */
final class Hidratador {

	private Hidratador() {
	}

	/** Define um campo (inclusive final e herdado) por reflexão. */
	static void definirCampo(Object alvo, String nome, Object valor) {
		Class<?> tipo = alvo.getClass();
		while (tipo != null) {
			try {
				Field campo = tipo.getDeclaredField(nome);
				campo.setAccessible(true);
				campo.set(alvo, valor);
				return;
			} catch (NoSuchFieldException procurarNaSuperclasse) {
				tipo = tipo.getSuperclass();
			} catch (IllegalAccessException e) {
				throw new IllegalStateException("Não foi possível definir o campo " + nome + ".", e);
			}
		}
		throw new IllegalStateException("Campo " + nome + " não encontrado em " + alvo.getClass().getName());
	}

	/** Lê um campo (inclusive final e herdado) por reflexão. */
	static Object lerCampo(Object alvo, String nome) {
		Class<?> tipo = alvo.getClass();
		while (tipo != null) {
			try {
				Field campo = tipo.getDeclaredField(nome);
				campo.setAccessible(true);
				return campo.get(alvo);
			} catch (NoSuchFieldException procurarNaSuperclasse) {
				tipo = tipo.getSuperclass();
			} catch (IllegalAccessException e) {
				throw new IllegalStateException("Não foi possível ler o campo " + nome + ".", e);
			}
		}
		throw new IllegalStateException("Campo " + nome + " não encontrado em " + alvo.getClass().getName());
	}
}
