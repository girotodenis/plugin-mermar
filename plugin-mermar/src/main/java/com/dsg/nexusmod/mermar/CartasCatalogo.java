package com.dsg.nexusmod.mermar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.AtivacaoNpc;
import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.Direcao;
import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.EventoDetalhes;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.MomentoEvento;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.TipoAcaoRumor;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoConclusaoMissao;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/**
 * Monta os dados exibidos nos cartões das telas de catálogo: título, texto,
 * destaques numéricos e atributos de cada carta ou embarcação do catálogo.
 */
final class CartasCatalogo {

	record Atributo(String rotulo, String valor) {
		Atributo {
			rotulo = rotulo == null ? "" : rotulo.trim();
			valor = valor == null ? "" : valor.trim();
		}
	}

	record Dados(String id, String titulo, String subtitulo, String texto, boolean placeholder, String arte,
			String mercadoria, List<Atributo> destaques, List<Atributo> atributos, String pendencias) {
		Dados {
			destaques = List.copyOf(destaques);
			atributos = List.copyOf(atributos);
		}
	}

	private CartasCatalogo() {
	}

	static String tituloTela(TipoCarta tipo) {
		return switch (tipo) {
			case EVENTO -> "Eventos";
			case GLORIA -> "Glória";
			case CARGA -> "Carga";
			case MISSAO -> "Missões";
			case RUMOR -> "Rumores";
			default -> "Cartas";
		};
	}

	static String unidadeTela(TipoCarta tipo) {
		return switch (tipo) {
			case EVENTO, GLORIA, MISSAO, RUMOR -> "cartas";
			case CARGA -> "cartas de carga";
			default -> "cartas";
		};
	}

	static List<Dados> deCartas(Catalogo catalogo, TipoCarta tipo) {
		Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		List<Dados> resultado = new ArrayList<>();
		for (Carta carta : catalogo.cartas(tipo)) {
			resultado.add(dadosDeCarta(catalogo, carta, tipo));
		}
		return List.copyOf(resultado);
	}

	static Dados dadoDeCarta(Catalogo catalogo, Carta carta) {
		Objects.requireNonNull(carta, "carta é obrigatória");
		return dadosDeCarta(catalogo, carta, carta.tipo());
	}

	static List<Dados> deNavios(Catalogo catalogo) {
		Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		List<Dados> resultado = new ArrayList<>();
		for (Navio navio : catalogo.navios()) {
			resultado.add(dadosDeNavio(navio));
		}
		return List.copyOf(resultado);
	}

	private static Dados dadosDeCarta(Catalogo catalogo, Carta carta, TipoCarta tipo) {
		DetalhesCarta detalhes = carta.detalhes();
		String mercadoria = tipo == TipoCarta.CARGA ? catalogo.mercadoriaDaCarta(carta.id()).orElse("") : "";
		String titulo = tituloCarta(carta, detalhes, mercadoria);
		String subtitulo = carta.id() + " · " + rotuloTipoCarta(tipo, detalhes);
		String texto = textoVisivel(carta.texto());
		boolean placeholder = carta.placeholder() || detalhes.placeholder();
		List<Atributo> destaques = new ArrayList<>();
		List<Atributo> atributos = new ArrayList<>();
		StringBuilder pendencias = new StringBuilder();
		switch (tipo) {
			case EVENTO -> atributosEvento(catalogo, detalhes, destaques, atributos, pendencias);
			case GLORIA -> atributosGloria(catalogo, carta, atributos, pendencias);
			case MISSAO -> atributosMissao(catalogo, detalhes, destaques, atributos, pendencias);
			case RUMOR -> atributosRumor(catalogo, detalhes, destaques, atributos, pendencias);
			case CARGA -> atributosCarga(detalhes, atributos, destaques, pendencias);
			case MODIFICACAO -> atributosModificacao(catalogo, carta, detalhes, atributos, pendencias);
			case ARMA_ESPECIAL -> atributosArmaEspecial(carta, atributos, pendencias);
			default -> atributosGenericos(detalhes, atributos, pendencias);
		}
		return new Dados(carta.id(), titulo, subtitulo, texto, placeholder, arteDe(tipo), mercadoria,
				destaques, atributos, pendencias.toString());
	}

	private static Dados dadosDeNavio(Navio navio) {
		TipoNavio tipo = navio.tipo();
		List<Atributo> destaques = List.of(
				new Atributo("Rigidez", valorNavio(navio.rigidez())),
				new Atributo("Carga", valorNavio(navio.carga())),
				new Atributo("Tripulação", valorNavio(navio.tripulacao())),
				new Atributo("Canhões", valorNavio(navio.canhoes())),
				new Atributo("Manobra", valorNavio(navio.manobrabilidade())));
		List<Atributo> atributos = new ArrayList<>();
		adicionar(atributos, "Tipo", tipo.rotulo());
		adicionar(atributos, "Compra", tipo.podeComprar() ? tipo.precoCompra() + " ouros" : "não disponível");
		adicionar(atributos, "Venda", tipo.podeVender() ? tipo.precoVenda() + " ouros" : "não disponível");
		adicionar(atributos, "Miniaturas", navio.miniaturas() == null ? "não informadas"
				: navio.miniaturas() == 1 ? "1" : navio.miniaturas() + "");
		String texto = tipo.rotulo()
				+ " — embarcação do catálogo provisório (navios.md); atributos, correspondência com o jogo base e miniaturas pendentes de conferência.";
		return new Dados(navio.id(), tipo.rotulo(), navio.id() + " · Embarcação", texto, navio.placeholder(), "barcos",
				"", destaques, atributos, "");
	}

	private static String valorNavio(int valor) {
		return valor > 0 ? Integer.toString(valor) : "?";
	}

	private static String tituloCarta(Carta carta, DetalhesCarta detalhes, String mercadoria) {
		if (detalhes.nome() != null && !detalhes.nome().isBlank()) {
			return detalhes.nome();
		}
		if (detalhes.especialista() != null) {
			return rotuloEspecialista(detalhes.especialista());
		}
		if (mercadoria != null && !mercadoria.isBlank()) {
			return TokensCarga.nome(mercadoria);
		}
		return carta.id();
	}

	private static String rotuloTipoCarta(TipoCarta tipo, DetalhesCarta detalhes) {
		return switch (tipo) {
			case EVENTO -> detalhes.evento().entradaNpc() != null ? "NPC" : "Evento";
			case GLORIA -> detalhes.especialista() != null ? "Especialista" : "Glória";
			case MISSAO -> "Missão";
			case RUMOR -> "Rumor";
			case CARGA -> "Carga";
			case MODIFICACAO -> "Modificação";
			case ARMA_ESPECIAL -> "Arma especial";
		};
	}

	private static String arteDe(TipoCarta tipo) {
		return switch (tipo) {
			case EVENTO -> "evento";
			case GLORIA -> "gloria";
			case CARGA -> "carga";
			case MISSAO -> "missao";
			case RUMOR -> "rumor";
			default -> "evento";
		};
	}

	private static String textoVisivel(String texto) {
		String limpo = texto == null ? "" : texto.trim();
		if (limpo.startsWith("[placeholder]")) {
			limpo = limpo.substring("[placeholder]".length()).trim();
		}
		return limpo;
	}

	private static void atributosEvento(Catalogo catalogo, DetalhesCarta detalhes, List<Atributo> destaques,
			List<Atributo> atributos, StringBuilder pendencias) {
		adicionarEfeito(detalhes, atributos);
		EventoDetalhes evento = detalhes.evento();
		if (evento.momento() != null) {
			adicionar(atributos, "Momento", rotuloMomento(evento.momento()));
		}
		adicionar(atributos, "Local", rotuloLocal(catalogo, detalhes.local()));
		if (!evento.ativacoes().isEmpty()) {
			adicionar(atributos, "Ativações", rotuloAtivacoes(evento.ativacoes()));
		}
		EntradaNpc npc = evento.entradaNpc();
		if (npc != null) {
			adicionar(atributos, "NPC", npc.capitao() + " (" + npc.id() + ")");
			adicionar(atributos, "Categoria", npc.categoria() == CategoriaNpc.NAVAL ? "Naval" : "Pirata");
			if (npc.nacao() != null && npc.nacao() != Nacao.DESCONHECIDA) {
				adicionar(atributos, "Nação", rotuloNacao(npc.nacao()));
			}
			if (npc.embarcacao() != null) {
				adicionar(atributos, "Embarcação", npc.embarcacao().rotulo());
			}
			adicionar(atributos, "Zona", rotuloLocal(catalogo, npc.zonaId()));
			adicionar(atributos, "Perícias", rotuloPericias(npc.pericias()));
			adicionar(atributos, "Entrada", npc.rodada() <= 0 ? "Final da rodada da carta"
					: "Rodada " + npc.rodada());
		}
		for (Map.Entry<String, String> parametro : evento.parametros().entrySet()) {
			String rotulo = rotuloParametro(parametro.getKey());
			Integer numero = inteiroOuNulo(parametro.getValue());
			if (numero != null) {
				adicionarDestaque(destaques, rotulo, numero);
			} else {
				adicionar(atributos, rotulo, humanizarValor(parametro.getValue()));
			}
		}
		adicionarMetadados(detalhes, atributos, pendencias);
	}

	private static void atributosGloria(Catalogo catalogo, Carta carta, List<Atributo> atributos,
			StringBuilder pendencias) {
		DetalhesCarta detalhes = carta.detalhes();
		adicionarEfeito(detalhes, atributos);
		if (detalhes.especialista() != null) {
			adicionar(atributos, "Especialista", rotuloEspecialista(detalhes.especialista()));
			String passivo = passivoEspecialista(detalhes.especialista());
			if (!passivo.isBlank()) {
				adicionar(atributos, "Passivo", passivo);
			}
			adicionar(atributos, "Situação",
					Especialista.efeitoProvisorioAplicavel(detalhes)
							? "Especialista provisório (contratável)"
							: "Bloqueado: " + Especialista.motivoPlaceholder(detalhes));
		} else {
			Gloria gloria = new Gloria(carta);
			String situacao;
			if (!gloria.efeitoProvisorioAplicavel()) {
				situacao = "Bloqueado: " + gloria.motivoPlaceholder();
			} else if (Partida.efeitoGloriaImplementado(gloria.efeitoCodigo())) {
				situacao = "Efeito provisório aplicável";
			} else {
				situacao = "Bloqueado: efeito não implementado";
			}
			adicionar(atributos, "Situação", situacao);
		}
		adicionar(atributos, "Local", rotuloLocal(catalogo, detalhes.local()));
		if (!detalhes.janelas().isEmpty()) {
			adicionar(atributos, "Janelas", rotuloJanelas(detalhes.janelas()));
		}
		if (detalhes.revelarAoInvestigar()) {
			adicionar(atributos, "Revelar ao investigar", "Sim");
		}
		if (detalhes.manterVisivelAposInvestigar()) {
			adicionar(atributos, "Manter visível", "Sim");
		}
		if (detalhes.permiteOutroRumor()) {
			adicionar(atributos, "Permite outro rumor", "Sim");
		}
		adicionarMetadados(detalhes, atributos, pendencias);
	}

	private static void atributosMissao(Catalogo catalogo, DetalhesCarta detalhes, List<Atributo> destaques,
			List<Atributo> atributos, StringBuilder pendencias) {
		adicionarEfeito(detalhes, atributos);
		adicionar(atributos, "Local", rotuloLocal(catalogo, detalhes.local()));
		adicionar(atributos, "Conclusão em", rotuloLocal(catalogo, detalhes.localConclusao()));
		if (detalhes.pericia() != null) {
			adicionar(atributos, "Perícia", rotuloPericia(detalhes.pericia()));
		}
		if (detalhes.conclusaoMissao() != null) {
			adicionar(atributos, "Conclusão", rotuloConclusao(detalhes.conclusaoMissao()));
		}
		if (detalhes.recompensaOuro() > 0) {
			adicionarDestaque(destaques, "Recompensa", detalhes.recompensaOuro());
		}
		adicionarMetadados(detalhes, atributos, pendencias);
	}

	private static void atributosRumor(Catalogo catalogo, DetalhesCarta detalhes, List<Atributo> destaques,
			List<Atributo> atributos, StringBuilder pendencias) {
		adicionarEfeito(detalhes, atributos);
		adicionar(atributos, "Local", rotuloLocal(catalogo, detalhes.local()));
		if (detalhes.acaoRumor() != null) {
			adicionar(atributos, "Ação", rotuloAcaoRumor(detalhes.acaoRumor()));
		}
		if (detalhes.pericia() != null) {
			adicionar(atributos, "Perícia", rotuloPericia(detalhes.pericia()));
		}
		if (detalhes.recompensaOuro() > 0) {
			adicionarDestaque(destaques, "Recompensa", detalhes.recompensaOuro());
		}
		if (detalhes.revelarAoInvestigar()) {
			adicionar(atributos, "Revelar ao investigar", "Sim");
		}
		if (detalhes.manterVisivelAposInvestigar()) {
			adicionar(atributos, "Manter visível", "Sim");
		}
		if (detalhes.permiteOutroRumor()) {
			adicionar(atributos, "Permite outro rumor", "Sim");
		}
		adicionarMetadados(detalhes, atributos, pendencias);
	}

	private static void atributosCarga(DetalhesCarta detalhes, List<Atributo> atributos, List<Atributo> destaques,
			StringBuilder pendencias) {
		if (detalhes.saqueOuro() > 0) {
			adicionarDestaque(destaques, "Saque", detalhes.saqueOuro());
		}
		if (detalhes.iconeFuga() > 0) {
			destaques.add(new Atributo("Fuga", "+" + detalhes.iconeFuga()));
		}
		for (LocalImpacto local : LocalImpacto.values()) {
			int valor = detalhes.impacto(local);
			if (valor > 0) {
				destaques.add(new Atributo(rotuloImpacto(local), Integer.toString(valor)));
			}
		}
		adicionarEfeito(detalhes, atributos);
		adicionarMetadados(detalhes, atributos, pendencias);
	}

	private static void atributosGenericos(DetalhesCarta detalhes, List<Atributo> atributos,
			StringBuilder pendencias) {
		adicionarEfeito(detalhes, atributos);
		adicionar(atributos, "Local", detalhes.local());
		adicionarMetadados(detalhes, atributos, pendencias);
	}

	private static void atributosModificacao(Catalogo catalogo, Carta carta, DetalhesCarta detalhes,
			List<Atributo> atributos, StringBuilder pendencias) {
		Optional<TipoModificacao> tipo = catalogo.tipoModificacaoDaCarta(carta.id());
		if (tipo.isPresent()) {
			adicionar(atributos, "Tipo", tipo.get().rotulo());
			adicionar(atributos, "Efeito", tipo.get().efeito());
		} else {
			adicionar(atributos, "Classificação", "pendente (MODIFICACAO_PENDENTE)");
		}
		adicionarMetadados(detalhes, atributos, pendencias);
	}

	private static void atributosArmaEspecial(Carta carta, List<Atributo> atributos, StringBuilder pendencias) {
		DetalhesCarta detalhes = carta.detalhes();
		Optional<ArmasEspeciais.Tipo> tipo = ArmasEspeciais.classificarEstruturado(carta);
		if (tipo.isPresent()) {
			adicionar(atributos, "Tipo", tipo.get().rotulo());
			adicionar(atributos, "Efeito", tipo.get().descricao());
			adicionar(atributos, "Situação", carta.placeholder() || detalhes.placeholder()
					? "Provisório (tipo estruturado sem confirmação oficial)"
					: "Tipo confirmado");
		} else {
			adicionar(atributos, "Classificação", "pendente (ARMA_INVALIDA)");
		}
		adicionarMetadados(detalhes, atributos, pendencias);
	}

	/** Nome visível da carta de glória no catálogo, ou o próprio id se desconhecida. */
	static String nomeCartaGloria(Catalogo catalogo, String cartaId) {
		if (catalogo == null || cartaId == null || cartaId.isBlank()) {
			return cartaId == null ? "" : cartaId;
		}
		for (Carta carta : catalogo.cartas(TipoCarta.GLORIA)) {
			if (carta.id().equals(cartaId)) {
				String nome = carta.detalhes().nome();
				return nome == null || nome.isBlank() ? cartaId : nome;
			}
		}
		return cartaId;
	}

	static String rotuloArmaEspecial(Carta carta) {
		Optional<ArmasEspeciais.Tipo> tipo = ArmasEspeciais.classificar(carta);
		String base = tipo.map(ArmasEspeciais.Tipo::rotulo)
				.orElse(carta.detalhes().nome().isBlank() ? carta.id() : carta.detalhes().nome());
		String rotulo = base + " · " + carta.id();
		if (tipo.isEmpty()) {
			rotulo += " — classificação pendente";
		}
		if (carta.placeholder() || carta.detalhes().placeholder()) {
			rotulo += " [PROVISÓRIO]";
		}
		return rotulo;
	}

	private static void adicionarEfeito(DetalhesCarta detalhes, List<Atributo> atributos) {
		if (!detalhes.efeito().codigo().isBlank()) {
			adicionar(atributos, "Efeito", humanizarCodigo(detalhes.efeito().codigo()));
		}
	}

	private static void adicionarMetadados(DetalhesCarta detalhes, List<Atributo> atributos,
			StringBuilder pendencias) {
		List<Map.Entry<String, String>> entradas = new ArrayList<>(detalhes.metadados().entrySet());
		entradas.sort(Map.Entry.comparingByKey());
		for (Map.Entry<String, String> entrada : entradas) {
			String chave = entrada.getKey();
			String valor = entrada.getValue();
			if ("confirmacao-pendente".equals(chave)) {
				if (pendencias.length() > 0) {
					pendencias.append("; ");
				}
				pendencias.append(humanizarValor(valor));
				continue;
			}
			String textoValor = "posicao-carta".equals(chave) ? valor : humanizarValor(valor);
			adicionar(atributos, rotuloMetadado(chave), textoValor);
		}
	}

	private static void adicionar(List<Atributo> atributos, String rotulo, String valor) {
		if (rotulo == null || rotulo.isBlank() || valor == null || valor.isBlank()) {
			return;
		}
		atributos.add(new Atributo(rotulo, valor));
	}

	private static void adicionarDestaque(List<Atributo> destaques, String rotulo, int valor) {
		if (valor <= 0) {
			return;
		}
		destaques.add(new Atributo(rotulo, Integer.toString(valor)));
	}

	private static Integer inteiroOuNulo(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		try {
			return Integer.valueOf(valor.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static String rotuloLocal(Catalogo catalogo, String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		MapaCatalogo mapa = catalogo == null ? null : catalogo.mapa();
		if (mapa != null) {
			ZonaMapa porto = mapa.portosPorId().get(id);
			if (porto != null) {
				String nome = porto.porto().isBlank() ? porto.nome() : porto.porto();
				return nome + " (" + id + ")";
			}
			ZonaMapa zona = mapa.zona(id).orElse(null);
			if (zona != null) {
				return zona.nome() + " (" + id + ")";
			}
		}
		return id;
	}

	private static String rotuloAtivacoes(List<AtivacaoNpc> ativacoes) {
		List<String> partes = new ArrayList<>();
		for (AtivacaoNpc ativacao : ativacoes) {
			StringBuilder parte = new StringBuilder();
			if (ativacao.categoria() == CategoriaNpc.NAVAL) {
				parte.append("Naval ").append(rotuloNacao(ativacao.nacao()));
			} else {
				parte.append("Pirata");
				if (ativacao.embarcacao() != null) {
					parte.append(' ').append(ativacao.embarcacao().rotulo());
				}
			}
			parte.append(' ').append(rotuloDirecao(ativacao.direcao()));
			partes.add(parte.toString());
		}
		return String.join(" · ", partes);
	}

	private static String rotuloPericias(Pericias pericias) {
		if (pericias == null) {
			return "";
		}
		List<String> partes = new ArrayList<>();
		for (Pericia pericia : Pericia.values()) {
			int valor = pericias.valor(pericia);
			if (valor > 0) {
				partes.add(rotuloPericia(pericia) + " " + valor);
			}
		}
		return partes.isEmpty() ? "não informadas" : String.join(" · ", partes);
	}

	private static String rotuloNacao(Nacao nacao) {
		if (nacao == null) {
			return "Desconhecida";
		}
		return switch (nacao) {
			case ESPANHA -> "Espanha";
			case INGLATERRA -> "Inglaterra";
			case FRANCA -> "França";
			case HOLANDA -> "Holanda";
			case DESCONHECIDA -> "Desconhecida";
		};
	}

	private static String rotuloPericia(Pericia pericia) {
		return switch (pericia) {
			case NAVEGACAO -> "Navegação";
			case RASTREAR -> "Rastrear";
			case LIDERANCA -> "Liderança";
			case INFLUENCIA -> "Influência";
		};
	}

	private static String rotuloDirecao(Direcao direcao) {
		return switch (direcao) {
			case NORTE -> "Norte";
			case LESTE -> "Leste";
			case SUL -> "Sul";
			case OESTE -> "Oeste";
		};
	}

	private static String rotuloMomento(MomentoEvento momento) {
		return switch (momento) {
			case IMEDIATO -> "Imediato";
			case DURANTE_TURNOS -> "Durante turnos";
			case FIM_DA_RODADA -> "Fim da rodada";
		};
	}

	private static String rotuloJanelas(java.util.Set<ContextoUso> janelas) {
		List<String> partes = new ArrayList<>();
		for (ContextoUso contexto : ContextoUso.values()) {
			if (janelas.contains(contexto)) {
				partes.add(switch (contexto) {
					case FORA_COMBATE -> "Fora de combate";
					case COMBATE_NAVAL -> "Combate naval";
					case COMBATE_TRIPULACAO -> "Combate de tripulação";
					case ATAQUE_MERCANTE -> "Ataque mercante";
				});
			}
		}
		return String.join(" · ", partes);
	}

	private static String rotuloAcaoRumor(TipoAcaoRumor acao) {
		return switch (acao) {
			case PORTO -> "Porto";
			case RASTREAR -> "Rastrear";
		};
	}

	private static String rotuloConclusao(TipoConclusaoMissao conclusao) {
		return switch (conclusao) {
			case ACAO_PORTO -> "Ação de porto";
			case RASTREAR_NO_MAR -> "Rastrear no mar";
			case DERROTAR_EMBARCACAO -> "Derrotar embarcação";
			case DERROTAR_PIRATA -> "Derrotar pirata";
			case ATAQUE_MERCANTE -> "Ataque mercante";
			case COMBATE_TRIPULACAO -> "Combate de tripulação";
			case VENDA -> "Venda";
			case TRANSPORTE_ENTRE_PORTOS -> "Transporte entre portos";
			case SEQUENCIA_DE_TESTES -> "Sequência de testes (Rastrear → Influência)";
			case CONTAGEM_DE_BONUS -> "Contagem de bônus";
			case PROGRESSO_EM_PORTOS -> "Progresso em portos";
		};
	}

	static String passivoEspecialista(TipoEspecialista especialista) {
		if (especialista == null) {
			return "";
		}
		return switch (especialista) {
			case COMISSARIO_DE_BORDO -> "Recebe +"
					+ com.dsg.nexusmod.mermar.dominio.efeito.especialista.ComissarioDeBordo.BONUS_POR_VENDA
					+ " ouros extras por venda no porto (uma vez por venda) e é imune a cartas de "
					+ "glória que afetam negativamente sua carga ou ouro (como Malandragem).";
			case PRISIONEIRO_LIBERTADO -> "Anula 1 impacto na tripulação uma vez por batalha/ataque "
					+ "(combate de tripulação e ataque mercante), permanente enquanto contratado.";
			default -> "";
		};
	}

	static String passivoEspecialista(String codigo) {
		if (codigo == null || codigo.isBlank()) {
			return "";
		}
		try {
			return passivoEspecialista(TipoEspecialista.valueOf(codigo.trim().toUpperCase(Locale.ROOT)));
		} catch (IllegalArgumentException e) {
			return "";
		}
	}

	private static String rotuloEspecialista(TipoEspecialista especialista) {
		return switch (especialista) {
			case COMISSARIO_DE_BORDO -> "Comissário de bordo";
			case MEDICO_DO_NAVIO -> "Médico do navio";
			case MESTRE_EM_VELEJAR -> "Mestre em velejar";
			case MESTRE_DAS_ARMAS -> "Mestre das armas";
			case MESTRE_CARPINTEIRO -> "Mestre carpinteiro";
			case MESTRE_ATIRADOR -> "Mestre atirador";
			case OBSERVADOR -> "Observador";
			case CAPITAO_ATIRADOR -> "Capitão atirador";
			case DONALDO_DOZE_BOLSOS -> "Donaldo Doze Bolsos";
			case PRISIONEIRO_LIBERTADO -> "Prisioneiro libertado";
		};
	}

	private static String rotuloImpacto(LocalImpacto local) {
		return switch (local) {
			case CASCO -> "Casco";
			case CARGA -> "Carga";
			case MASTROS -> "Mastros";
			case TRIPULACAO -> "Tripulação";
			case CANHOES -> "Canhões";
		};
	}

	private static String rotuloParametro(String chave) {
		if (chave == null) {
			return "";
		}
		return switch (chave.trim().toLowerCase(Locale.ROOT)) {
			case "intensidade" -> "Intensidade";
			case "fichas" -> "Fichas";
			default -> humanizarChave(chave);
		};
	}

	private static String rotuloMetadado(String chave) {
		if (chave == null) {
			return "";
		}
		return switch (chave.trim()) {
			case "regra-especial" -> "Regra especial";
			case "conclusao-zona" -> "Zona de conclusão";
			case "recompensa-por-sucesso" -> "Recompensa por sucesso";
			case "bonus-ouro" -> "Bônus em ouro";
			case "adversario-tripulacao" -> "Tripulação adversária";
			case "adversario-lideranca" -> "Liderança adversária";
			case "opcao-1" -> "Opção 1";
			case "opcao-2" -> "Opção 2";
			case "personagem" -> "Personagem";
			case "requisito" -> "Requisito";
			case "posicao-carta" -> "Posição";
			case "incremento-tripulacao" -> "Incremento de tripulação";
			case "incremento-manobrabilidade" -> "Incremento de manobrabilidade";
			case "incremento-carga" -> "Incremento de carga";
			case "incremento-canhoes" -> "Incremento de canhões";
			case "absorve-impacto" -> "Absorve impacto";
			case "custo-reativacao" -> "Custo de reativação";
			case "impacto-apos-fuga" -> "Impacto após fuga";
			case "local-impacto" -> "Local do impacto";
			case "regra-condicional" -> "Regra condicional";
			case "gatilho" -> "Gatilho";
			case "acao" -> "Ação";
			case "copia" -> "Cópia";
			default -> humanizarChave(chave);
		};
	}

	static String humanizarCodigo(String codigo) {
		String texto = humanizarChave(codigo).toLowerCase(Locale.ROOT);
		if (texto.isEmpty()) {
			return "";
		}
		return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
	}

	private static String humanizarChave(String chave) {
		String texto = chave.replace('_', ' ').replace('-', ' ').replaceAll("\\s+", " ").trim();
		if (texto.isEmpty()) {
			return "";
		}
		return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
	}

	private static String humanizarValor(String valor) {
		if (valor == null) {
			return "";
		}
		String texto = valor.replace(',', ' ').replace("+", " + ").replace('-', ' ').replace('_', ' ')
				.replaceAll("\\s+", " ").trim();
		if (texto.isEmpty()) {
			return "";
		}
		List<String> partes = new ArrayList<>();
		for (String parte : texto.split(" ")) {
			if (parte.isEmpty()) {
				continue;
			}
			if ("+".equals(parte)) {
				partes.add("+");
				continue;
			}
			partes.add(switch (parte.toLowerCase(Locale.ROOT)) {
				case "influencia" -> "Influência";
				case "lideranca" -> "Liderança";
				case "navegacao" -> "Navegação";
				case "tripulacao" -> "Tripulação";
				default -> parte;
			});
		}
		return String.join(" ", partes);
	}
}
