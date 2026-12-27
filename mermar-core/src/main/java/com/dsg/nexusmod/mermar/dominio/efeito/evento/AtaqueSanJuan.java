package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

/**
 * Carta EVENTO {@code ATAQUE_SAN_JUAN} (carta de ataque ao porto de San Juan).
 *
 * <p>Troca a nação do porto indicado pela carta (parâmetro {@code porto}, com
 * fallback para o local da carta) por uma nação sorteada entre Inglaterra,
 * França e Holanda, guardando a nação anterior para restauração pelo fluxo
 * externo no fim da rodada quando a carta não for mantida. No início de cada
 * turno o fluxo externo desloca capitães presentes nesse porto para o mar da
 * zona. Se o porto da carta não estiver confirmado no mapa, retorna não
 * aplicado. Estratégia sem estado.</p>
 */
public enum AtaqueSanJuan implements EfeitoEvento {
	INSTANCIA;

	/**
	 * Define a nova nação do porto do evento.
	 *
	 * @param contexto contrato de estado da partida
	 * @param evento   carta de evento com o porto (parâmetro ou local)
	 * @return resultado não aplicado com o id do porto quando não confirmado no
	 *         mapa; caso contrário, aplicado com a nação sorteada
	 */
	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		String portoId = portoDoEvento(evento);
		Porto porto = portoId == null ? null : contexto.porto(portoId).orElse(null);
		if (portoId == null || porto == null) {
			return new ResultadoEfeito(false, false,
					"Porto do evento de San Juan não confirmado no mapa: " + portoId);
		}
		List<Nacao> candidatas = new ArrayList<>(List.of(Nacao.INGLATERRA, Nacao.FRANCA, Nacao.HOLANDA));
		Nacao escolhida = candidatas.get(contexto.proximoInt(candidatas.size()));
		contexto.guardarNacaoPortoAnterior(evento.id(), porto.nacao());
		contexto.definirNacaoPorto(portoId, escolhida);
		return new ResultadoEfeito(true, false,
				"Porto " + portoId + " passa a " + escolhida.name() + " até o fim do efeito");
	}

	private static String portoDoEvento(Evento evento) {
		String porto = evento.parametro("porto");
		if (porto == null || porto.isBlank()) {
			porto = evento.local();
		}
		return porto == null || porto.isBlank() ? null : porto.trim();
	}
}
