package com.dsg.nexusmod.mermar.aplicacao.projecao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.FixtureMapaOficial;
import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

class ProjecaoCombateEscoltaTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final String NPC_ESCOLTA = "NPC-NAV";
	private static final String CARTA_ESCOLTA = "CARTA-GLORIA-13";

	@Test
	void visaoPublicaDoCombateUsaNavioNavalQuandoEscoltaAtivaESemEscoltaUsaJogador() {
		Catalogo catalogo = FixtureMapaOficial.catalogo();
		Preparacao preparacao = new Preparacao(catalogo, List.of(J1, J2),
				new FixtureMapaOficial.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.ESCUNA);
		preparacao.escolherNavio(J2, TipoNavio.CARAVELA);
		// Navio do jogador com valores distintos dos atributos-base da Fragata (3/3/3/3/3).
		preparacao.substituirNavio(J1, new Navio("NAVIO-J1", TipoNavio.ESCUNA, 2, 2, 1, 1, 1, false));
		preparacao.substituirNavio(J2, new Navio("NAVIO-J2", TipoNavio.CARAVELA, 4, 2, 2, 2, 5, false));
		int navegacaoJogador = preparacao.capitao(J1) == null ? 0
				: preparacao.capitao(J1).valor(Pericia.NAVEGACAO);
		int navegacaoEscolta = navegacaoJogador == 5 ? 4 : 5;

		Partida partida = new Partida("M-ESC", List.of(J1, J2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.acessoEfeitos().definirOuro(J1, 10);
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(new Npc(NPC_ESCOLTA, "Capitão " + NPC_ESCOLTA, CategoriaNpc.NAVAL,
				Nacao.ESPANHA, TipoNavio.FRAGATA, new Pericias(navegacaoEscolta, 2, 2, 0), "Z01", false));
		Carta carta = catalogo.cartas(TipoCarta.GLORIA).stream()
				.filter(c -> c.id().equals(CARTA_ESCOLTA)).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria(J1, carta);

		partida.iniciarCombateNaval(J1, J2);
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_ESCOLTA),
				partida.decisaoPendente().id());

		ObjetoJson jogadorSemEscolta = participantesDoCombate(partida, J1).get(J1);
		assertEquals("JOGADOR", jogadorSemEscolta.getString("tipo").orElse(""));
		assertEquals("ESCUNA", jogadorSemEscolta.getString("navioTipo").orElse(""));
		assertEquals(2, inteiro(jogadorSemEscolta, "casco"));
		assertEquals(2, inteiro(jogadorSemEscolta, "cascoMax"));
		assertEquals(2, inteiro(jogadorSemEscolta, "velame"));
		assertEquals(2, inteiro(jogadorSemEscolta, "velameMax"));
		assertEquals(1, inteiro(jogadorSemEscolta, "tripulacao"));
		assertEquals(1, inteiro(jogadorSemEscolta, "tripulacaoMax"));
		assertEquals(1, inteiro(jogadorSemEscolta, "canhoes"));
		assertEquals(1, inteiro(jogadorSemEscolta, "canhoesMax"));
		assertEquals(2, inteiro(jogadorSemEscolta, "carga"));
		assertEquals(2, inteiro(jogadorSemEscolta, "cargaMax"));
		assertEquals(1, inteiro(jogadorSemEscolta, "manobrabilidade"));
		assertEquals(navegacaoJogador, inteiro(jogadorSemEscolta, "navegacao"));

		responder(partida, CARTA_ESCOLTA + "@LUTAR@" + NPC_ESCOLTA);

		Map<String, ObjetoJson> participantes = participantesDoCombate(partida, J1);
		ObjetoJson jogadorComEscolta = participantes.get(J1);
		assertEquals("JOGADOR", jogadorComEscolta.getString("tipo").orElse(""));
		assertEquals("AGRESSOR", jogadorComEscolta.getString("papel").orElse(""));
		assertEquals(jogadorSemEscolta.getString("capitaoId").orElse(""),
				jogadorComEscolta.getString("capitaoId").orElse(""));
		assertEquals(jogadorSemEscolta.getString("capitaoNome").orElse(""),
				jogadorComEscolta.getString("capitaoNome").orElse(""));
		assertEquals(jogadorSemEscolta.getString("nacionalidade").orElse(""),
				jogadorComEscolta.getString("nacionalidade").orElse(""));
		assertEquals("FRAGATA", jogadorComEscolta.getString("navioTipo").orElse(""));
		assertEquals("Fragata", jogadorComEscolta.getString("navioTipoRotulo").orElse(""));
		assertEquals(3, inteiro(jogadorComEscolta, "casco"));
		assertEquals(3, inteiro(jogadorComEscolta, "cascoMax"));
		assertEquals(3, inteiro(jogadorComEscolta, "velame"));
		assertEquals(3, inteiro(jogadorComEscolta, "velameMax"));
		assertEquals(3, inteiro(jogadorComEscolta, "tripulacao"));
		assertEquals(3, inteiro(jogadorComEscolta, "tripulacaoMax"));
		assertEquals(3, inteiro(jogadorComEscolta, "canhoes"));
		assertEquals(3, inteiro(jogadorComEscolta, "canhoesMax"));
		assertEquals(3, inteiro(jogadorComEscolta, "carga"));
		assertEquals(3, inteiro(jogadorComEscolta, "cargaMax"));
		assertEquals(3, inteiro(jogadorComEscolta, "manobrabilidade"));
		assertEquals(navegacaoEscolta, inteiro(jogadorComEscolta, "navegacao"));
		assertEquals(2, inteiro(jogadorComEscolta, "lideranca"));

		// Dano aplicado durante a escolta incide no navio naval e aparece na projeção pública.
		partida.acessoEfeitos().aplicarUmPontoDanoParticipante(J1, LocalImpacto.CASCO);
		partida.acessoEfeitos().aplicarUmPontoDanoParticipante(J1, LocalImpacto.MASTROS);
		partida.acessoEfeitos().aplicarUmPontoDanoParticipante(J1, LocalImpacto.CARGA);
		partida.acessoEfeitos().aplicarUmPontoDanoParticipante(J1, LocalImpacto.TRIPULACAO);
		ObjetoJson jogadorAposDano = participantesDoCombate(partida, J1).get(J1);
		assertEquals(2, inteiro(jogadorAposDano, "casco"));
		assertEquals(3, inteiro(jogadorAposDano, "cascoMax"));
		assertEquals(2, inteiro(jogadorAposDano, "velame"));
		assertEquals(2, inteiro(jogadorAposDano, "carga"));
		assertEquals(2, inteiro(jogadorAposDano, "tripulacao"));
		assertEquals(0, partida.dano(J1, LocalImpacto.CASCO), "navio do jogador permanece intacto");

		// Participantes do combate são iguais para qualquer jogador (só o papel do topo muda).
		assertEquals(participantesDoCombate(partida, J1).toString(),
				participantesDoCombate(partida, J2).toString(),
				"visão pública dos participantes não pode depender do visualizador");
	}

	private static void responder(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao),
				"opção indisponível: " + opcao + " em " + decisao.opcoes());
		assertTrue(partida.aplicarComandoTipado(decisao.jogadorId(),
				partida.ultimaSequencia(decisao.jogadorId()) + 1,
				IntencaoJogo.resolverDecisao(decisao.id(), opcao).tipada()).aplicado(),
				"resposta deveria aplicar: " + opcao);
	}

	private static Map<String, ObjetoJson> participantesDoCombate(Partida partida, String visualizadorId) {
		ObjetoJson combate = partida.visaoPublicaPara(visualizadorId).paraJson()
				.getObject("combate").orElseThrow();
		Map<String, ObjetoJson> participantes = new LinkedHashMap<>();
		for (ValorJson valor : combate.getArray("participantes").orElse(ListaJson.empty()).values()) {
			if (valor instanceof ObjetoJson objeto) {
				participantes.put(objeto.getString("id").orElse(""), objeto);
			}
		}
		return participantes;
	}

	private static int inteiro(ObjetoJson objeto, String chave) {
		return objeto.getNumber(chave).orElse(BigDecimal.ZERO).intValue();
	}
}
