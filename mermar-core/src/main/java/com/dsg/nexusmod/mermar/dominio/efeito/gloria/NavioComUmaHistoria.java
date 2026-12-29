package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.ZonaMaritima;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoPreservacaoNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code NAVIO_COM_UMA_HISTORIA} (CARTA-GLORIA-37/40).
 *
 * <p>Quando o dono perde um combate de tripulação sem que o adversário
 * reivindique o navio, o agregado oferece esta carta em decisão logo após a
 * derrota. Confirmar preserva a embarcação (tipo e danos fora da tripulação)
 * para o novo capitão iniciar na mesma zona do combate com a tripulação
 * recuperada; a carta é descartada. O uso direto fora dessa janela é
 * rejeitado. Estratégia sem estado.</p>
 */
public enum NavioComUmaHistoria implements EfeitoGloria, EfeitoPreservacaoNavio {
	INSTANCIA;

	/**
	 * Rejeita o uso direto da carta: ela só é oferecida na decisão aberta logo
	 * após a derrota em combate de tripulação sem reivindicação do navio.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return nunca retorna; sempre lança rejeição de janela
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria) + " só pode ser usada na decisão após perder um combate de tripulação "
						+ "sem que o adversário reivindique o navio");
	}

	@Override
	public Optional<Alvo> alvo(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			PosicaoNavio posicao) {
		if (contexto == null || jogadorId == null || posicao == null) {
			return Optional.empty();
		}
		Navio navio = contexto.navioDoJogador(jogadorId);
		if (navio == null || navio.tipo() == null) {
			return Optional.empty();
		}
		int cascoInicial = navio.valorInicial(LocalImpacto.CASCO);
		if (cascoInicial > 0 && contexto.danoDe(jogadorId, LocalImpacto.CASCO) >= cascoInicial) {
			return Optional.empty();
		}
		Map<LocalImpacto, Integer> danos = new EnumMap<>(LocalImpacto.class);
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local == LocalImpacto.TRIPULACAO) {
				continue;
			}
			int valor = contexto.danoDe(jogadorId, local);
			if (valor > 0) {
				danos.put(local, valor);
			}
		}
		return Optional.of(new Alvo(navio.tipo(), danos, posicao));
	}

	@Override
	public String descricaoOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, Alvo alvo) {
		String nome = nomeCarta(gloria);
		return nome + ": você perdeu o combate de tripulação e o adversário não reivindicou o navio. "
				+ "Confirmar inicia o novo capitão com " + alvo.tipo().rotulo() + " preservada"
				+ rotuloDanos(alvo) + " na mesma zona do combate (" + nomeZona(contexto, alvo.posicao())
				+ "), recuperando a tripulação; a carta é descartada. "
				+ "Recusar mantém o fluxo normal de sucessão/morte.";
	}

	@Override
	public String detalheUso(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, Alvo alvo) {
		String nome = nomeCarta(gloria);
		return nome + ": " + alvo.tipo().rotulo() + " preservada para o novo capitão"
				+ rotuloDanos(alvo) + " na mesma zona do combate ("
				+ nomeZona(contexto, alvo.posicao()) + "); tripulação recuperada e carta descartada";
	}

	private static String nomeZona(ContextoEfeitoGloria contexto, PosicaoNavio posicao) {
		String zonaId = posicao == null ? "" : posicao.zonaId();
		if (zonaId.isBlank()) {
			return "sem zona";
		}
		return contexto.zona(zonaId).map(ZonaMaritima::nome).filter(nome -> !nome.isBlank())
				.orElse(zonaId);
	}

	private static String rotuloDanos(Alvo alvo) {
		if (alvo.danos().isEmpty()) {
			return " (sem danos)";
		}
		List<String> partes = new ArrayList<>();
		for (Map.Entry<LocalImpacto, Integer> entrada : alvo.danos().entrySet()) {
			partes.add(rotuloLocal(entrada.getKey()) + " " + entrada.getValue());
		}
		return " (danos: " + String.join(", ", partes) + ")";
	}

	private static String rotuloLocal(LocalImpacto local) {
		return switch (local) {
			case CASCO -> "casco";
			case MASTROS -> "mastros";
			case CANHOES -> "canhões";
			case CARGA -> "carga";
			case TRIPULACAO -> "tripulação";
		};
	}
}
