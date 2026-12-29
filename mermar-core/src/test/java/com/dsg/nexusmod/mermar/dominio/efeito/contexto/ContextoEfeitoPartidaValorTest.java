package com.dsg.nexusmod.mermar.dominio.efeito.contexto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.FixtureMapaOficial;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.EfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.EfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.NpcId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PontosRecompensa;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

class ContextoEfeitoPartidaValorTest {

	private static Partida partidaRevelada() {
		Preparacao preparacao = new Preparacao(FixtureMapaOficial.catalogo(), List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-VO-CONTEXTO", List.of("J1", "J2"), preparacao);
	}

	@Test
	void sobrecargasTipadasDelegamAsMesmasOperacoesDosContextos() {
		Partida partida = partidaRevelada();
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(partida);
		JogadorId j1 = JogadorId.de("J1");
		JogadorId j2 = JogadorId.de("J2");

		contexto.definirOuro(j1, Ouro.de(47));
		assertEquals(47, partida.ouro("J1"));
		assertEquals(contexto.ouroDe("J1"), contexto.ouroDe(j1));

		contexto.definirOuro("J2", 12);
		assertEquals(12, contexto.ouroDe(j2));

		int recompensaAntes = contexto.recompensaDe("J1", Nacao.ESPANHA);
		contexto.adicionarRecompensa(j1, Nacao.ESPANHA, PontosRecompensa.de(1), "teste de valor");
		assertEquals(recompensaAntes + 1, contexto.recompensaDe(j1, Nacao.ESPANHA));
		assertEquals(contexto.recompensaDe("J1", Nacao.ESPANHA),
				contexto.recompensaDe(j1, Nacao.ESPANHA));

		assertEquals(contexto.cargaDe("J1"), contexto.cargaDe(j1));
		assertEquals(contexto.rumoresSecretos("J1"), contexto.rumoresSecretos(j1));
		assertEquals(contexto.limiteRumores("J1"), contexto.limiteRumores(j1));
		assertEquals(contexto.danoDe("J1", LocalImpacto.CASCO),
				contexto.danoDe(j1, LocalImpacto.CASCO));
		assertEquals(contexto.porto("P01"), contexto.porto(PortoId.de("P01")));
		assertEquals(contexto.zona("Z01"), contexto.zona(ZonaId.de("Z01")));
		assertEquals(contexto.npcPorId("NPC-01"), contexto.npcPorId(NpcId.de("NPC-01")));
		assertEquals(contexto.posicaoDe("J1"), contexto.posicaoDe(j1));
		assertEquals(contexto.turnoDe("J1"), contexto.turnoDe(j1));
		assertEquals(contexto.efeitoRumorAtivo("J1", "QUALQUER"),
				contexto.efeitoRumorAtivo(j1, "QUALQUER"));

		String prefixo = "DEC";
		DecisaoId decisao = contexto.proximoDecisaoId(prefixo);
		assertTrue(decisao.value().startsWith(prefixo), decisao.value());
		assertEquals(DecisaoId.de(decisao.value()), decisao);
	}

	@Test
	void contratosDeEstrategiaMantemStringEOferecemSobrecargaComJogadorId() {
		Partida partida = partidaRevelada();
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(partida);
		String[] jogadorRecebido = new String[1];

		EfeitoRumor rumor = (ctx, jogadorId, r) -> {
			jogadorRecebido[0] = jogadorId;
			return new ResultadoEfeitoRumor(false, "rumor");
		};
		ResultadoEfeitoRumor resultadoRumor = rumor.aplicar(contexto, JogadorId.de("J1"), null);
		assertEquals("J1", jogadorRecebido[0]);
		assertEquals("rumor", resultadoRumor.detalhe());

		long[] sequenciaRecebida = new long[1];
		EfeitoGloria gloria = (ctx, jogadorId, sequencia, g) -> {
			jogadorRecebido[0] = jogadorId;
			sequenciaRecebida[0] = sequencia;
			return new ResultadoEfeitoGloria(false, "gloria", ObjetoJson.empty());
		};
		ResultadoEfeitoGloria resultadoGloria = gloria.aplicar(contexto, JogadorId.de("J2"), 9L, null);
		assertEquals("J2", jogadorRecebido[0]);
		assertEquals(9L, sequenciaRecebida[0]);
		assertEquals("gloria", resultadoGloria.detalhe());
	}
}
