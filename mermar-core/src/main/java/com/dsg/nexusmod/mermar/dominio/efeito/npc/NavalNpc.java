package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Saque;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

public enum NavalNpc implements ComportamentoAlvoNpc, EncontroRastreioNpc, EmbarcacaoNpc, DerrotaNpc {
	INSTANCIA;

	@Override
	public boolean elegivel(ContextoNpc contexto, Npc npc, String jogadorId) {
		if (invisivelParaMarinha(contexto, npc, jogadorId)) {
			return false;
		}
		int propria = contexto.recompensa(jogadorId, npc.nacao());
		int outras = contexto.recompensasDeOutrasNacoes(jogadorId, npc.nacao());
		return propria > 0 || outras > 0 || contexto.capitaoEmGuerraCom(jogadorId, npc.nacao());
	}

	private static boolean invisivelParaMarinha(ContextoNpc contexto, Npc npc, String jogadorId) {
		if (contexto.jogadorNaZona(jogadorId, RegrasNpc.ZONA_TRINIDAD)) {
			return true;
		}
		return contexto.jogadorNaZona(jogadorId, RegrasNpc.ZONA_TORTUGA)
				&& npc.nacao() == Nacao.FRANCA && contexto.jogadorEhPirata(jogadorId)
				&& contexto.temTabuleiro() && contexto.recompensa(jogadorId, Nacao.FRANCA) == 0;
	}

	@Override
	public int[] prioridade(ContextoNpc contexto, Npc npc, String jogadorId) {
		int propria = contexto.recompensa(jogadorId, npc.nacao());
		int outras = contexto.recompensasDeOutrasNacoes(jogadorId, npc.nacao());
		int guerra = contexto.capitaoEmGuerraCom(jogadorId, npc.nacao()) ? 1 : 0;
		return new int[] { propria, outras, guerra };
	}

	@Override
	public int valorRastreio(ContextoNpc contexto, Npc npc, String jogadorAlvo) {
		int pericia = npc.pericias().rastrear();
		if (!contexto.temTabuleiro()) {
			return pericia;
		}
		return Math.max(pericia, contexto.recompensa(jogadorAlvo, npc.nacao()));
	}

	@Override
	public boolean podeRastrear(ContextoNpc contexto, Npc npc, String jogadorId) {
		return !RegrasNpc.manOWarBloqueiaRastreio(contexto, npc);
	}

	@Override
	public boolean coresFalsasAplicavel(ContextoNpc contexto, Npc npc, String jogadorId) {
		return contexto.possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.CORES_FALSAS);
	}

	@Override
	public boolean exigeDoisSucessos(ContextoNpc contexto, Npc npc, String jogadorId) {
		boolean nassau = contexto.zonaOficial(RegrasNpc.ZONA_NASSAU)
				&& RegrasNpc.ZONA_NASSAU.equals(contexto.zonaDoJogador(jogadorId));
		return nassau || coresFalsasAplicavel(contexto, npc, jogadorId);
	}

	@Override
	public boolean permiteRerrolagemBasseTerre(ContextoNpc contexto, Npc npc, String jogadorId) {
		return npc.nacao() == Nacao.FRANCA && contexto.zonaOficial(RegrasNpc.ZONA_BASSE_TERRE)
				&& RegrasNpc.ZONA_BASSE_TERRE.equals(contexto.zonaDoJogador(jogadorId));
	}

	@Override
	public boolean consumirNobresEspanhois(ContextoNpc contexto, Npc npc, String jogadorId) {
		if (npc.nacao() != Nacao.ESPANHA) {
			return false;
		}
		return contexto.possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.NOBRES_ESPANHOIS)
				&& contexto.consumirRumorVisivel(jogadorId, EfeitoCarta.NOBRES_ESPANHOIS);
	}

	@Override
	public boolean emGuerraNaEntrada(ContextoNpc contexto, EntradaNpc entrada) {
		return contexto.nacaoEmGuerra(entrada.nacao());
	}

	@Override
	public void atualizarEmbarcacao(ContextoNpc contexto, Npc npc) {
		npc.definirEmbarcacao(contexto.nacaoEmGuerra(npc.nacao()) ? TipoNavio.MAN_O_WAR : TipoNavio.FRAGATA);
	}

	@Override
	public void aoDerrotar(ContextoNpc contexto, String vencedorId, Npc npc) {
		if (npc.nacao() != null && npc.nacao() != Nacao.DESCONHECIDA) {
			contexto.registrarRecompensaPorDerrotaNaval(vencedorId, npc.nacao());
		}
	}

	@Override
	public Saque.Oportunidade criarOportunidadeSaque(ContextoNpc contexto, String vencedorId, Npc npc) {
		int impactos = npc.dano(LocalImpacto.CARGA);
		List<Carta> compradas = new ArrayList<>();
		int ouro = 0;
		for (int i = 0; i < 3 && contexto.temPreparacao(); i++) {
			Optional<Carta> comprada = contexto.comprarCartaCarga();
			if (comprada.isEmpty()) {
				break;
			}
			compradas.add(comprada.get());
			ouro += comprada.get().detalhes().saqueOuro();
		}
		List<Carta> restantes = new ArrayList<>(compradas);
		for (int i = 0; i < impactos && !restantes.isEmpty(); i++) {
			Carta descartada = restantes.remove(contexto.proximoInt(restantes.size()));
			contexto.descartarCartaCarga(descartada);
		}
		List<Carga> cargas = new ArrayList<>();
		for (Carta carta : restantes) {
			cargas.add(new Carga(carta.id(), contexto.mercadoriaDaCargaId(carta.id())));
		}
		return RegrasNpc.oportunidadeSaque(contexto, npc, vencedorId, Saque.TipoAlvo.EMBARCACAO_NAVAL, ouro,
				cargas, impactos);
	}

	@Override
	public int premioDerrota(TipoNavio embarcacao) {
		return 0;
	}
}
