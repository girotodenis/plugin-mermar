package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Estado de uma ação de porto em andamento: porto/zona, atividades já
 * concluídas na ação (cada uma no máximo uma vez), bloqueio de novas vendas
 * após a troca de demanda e consulta de compra secreta aberta.
 */
public final class AcaoPorto {

	public static final String ATIVIDADE_VENDER = "VENDER";
	public static final String ATIVIDADE_COMPRAR = "COMPRAR";
	public static final String ATIVIDADE_ESTALEIRO = "ESTALEIRO";
	public static final String ATIVIDADE_RECRUTAR = "RECRUTAR";
	public static final String ATIVIDADE_MISSAO = "MISSAO";
	public static final String ATIVIDADE_RUMOR = "RUMOR";
	public static final String ATIVIDADE_INVESTIGAR_RUMOR = "INVESTIGAR_RUMOR";
	public static final String ATIVIDADE_ESPECIALISTA = "ESPECIALISTA";
	public static final String ATIVIDADE_ENTERRAR_OURO = "ENTERRAR_OURO";
	public static final String ATIVIDADE_ENTERRAR = ATIVIDADE_ENTERRAR_OURO;

	public static final String SERVICO_COMPRAR_NAVIO = "COMPRAR_NAVIO";
	public static final String SERVICO_REPARAR = "REPARAR";
	public static final String SERVICO_MODIFICACAO = "COMPRAR_MODIFICACAO";
	public static final String SERVICO_REATIVAR_CASCO = "REATIVAR_CASCO";
	public static final String SERVICO_ARMA_ESPECIAL = "ARMA_ESPECIAL";

	public static final String RECRUTAMENTO_TESTAR = "TESTAR";
	public static final String RECRUTAMENTO_CONFIRMAR = "CONFIRMAR";
	public static final String RECRUTAMENTO_CANCELAR = "CANCELAR";

	/**
	 * Item da consulta secreta de compra aberta ao jogador. Quando {@code custoFixo}
	 * é informado, o item é uma oferta extra com preço fixo e habilidade associada;
	 * caso contrário, representa uma mercadoria comum sem custo fechado.
	 *
	 * @param id identificador do item da oferta (obrigatório)
	 * @param mercadoria mercadoria vinculada ao item (normalizada; pode ser vazia)
	 * @param custoFixo custo fixo em ouros ou {@code null} para oferta comum
	 * @param habilidade habilidade vinculada à oferta extra (normalizada; pode ser vazia)
	 */
	public record ItemOferta(String id, String mercadoria, Integer custoFixo, String habilidade) {

		/** Cria uma oferta comum, sem custo fixo nem habilidade. */
		public ItemOferta(String id, String mercadoria) {
			this(id, mercadoria, null, "");
		}

		public ItemOferta {
			if (id == null || id.isBlank()) {
				throw new IllegalArgumentException("id do item da oferta é obrigatório");
			}
			mercadoria = mercadoria == null ? "" : mercadoria.trim();
			habilidade = habilidade == null ? "" : habilidade.trim();
			if (custoFixo != null && custoFixo < 0) {
				throw new IllegalArgumentException("custo fixo da oferta não pode ser negativo");
			}
		}

		/** Indica se o item é uma oferta extra (possui custo fixo definido). */
		public boolean ofertaExtra() {
			return custoFixo != null;
		}

		/** Serializa o item; os campos {@code custo} e {@code habilidade} só aparecem em ofertas extras. */
		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("id", id)
					.put("mercadoria", mercadoria);
			if (custoFixo != null) {
				builder.put("custo", java.math.BigDecimal.valueOf(custoFixo))
						.put("habilidade", habilidade);
			}
			return builder.build();
		}
	}

	private final String jogadorId;
	private final String zonaId;
	private final String portoId;
	private final Set<String> atividadesUtilizadas = new LinkedHashSet<>();
	private int pontosReparoGratuitosUtilizados;
	private boolean vendasBloqueadas;
	private boolean preferirOuroEnterrado;
	private boolean ofertaRerrolada;
	private List<ItemOferta> ofertaAberta;

	/**
	 * Cria a ação de porto de um jogador em um porto específico.
	 *
	 * @param jogadorId jogador dono da ação (obrigatório)
	 * @param zonaId zona do porto (normalizada para vazio quando ausente)
	 * @param portoId porto onde a ação ocorre (obrigatório)
	 * @throws IllegalArgumentException quando jogador ou porto estão ausentes/em branco
	 */
	public AcaoPorto(String jogadorId, String zonaId, String portoId) {
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador da ação de porto é obrigatório");
		}
		if (portoId == null || portoId.isBlank()) {
			throw new IllegalArgumentException("porto da ação é obrigatório");
		}
		this.jogadorId = jogadorId;
		this.zonaId = zonaId == null ? "" : zonaId;
		this.portoId = portoId;
	}

	public String jogadorId() {
		return jogadorId;
	}

	public String zonaId() {
		return zonaId;
	}

	public String portoId() {
		return portoId;
	}

	/** Indica se a ação pertence exatamente ao jogador e ao porto informados. */
	public boolean pertenceA(String jogador, String porto) {
		return jogadorId.equals(jogador) && portoId.equals(porto);
	}

	/** Indica se a atividade com a chave informada já foi utilizada nesta ação (cada uma no máximo uma vez). */
	public boolean utilizada(String chave) {
		return atividadesUtilizadas.contains(chave);
	}

	/**
	 * Registra a atividade como utilizada nesta ação de porto.
	 *
	 * @param chave chave da atividade (obrigatória)
	 */
	public void registrar(String chave) {
		Objects.requireNonNull(chave, "atividade é obrigatória");
		atividadesUtilizadas.add(chave);
	}

	public boolean possuiAtividade() {
		return !atividadesUtilizadas.isEmpty();
	}

	/** Cópia imutável (preservando a ordem de registro) das atividades já utilizadas. */
	public Set<String> atividadesUtilizadas() {
		return Set.copyOf(atividadesUtilizadas);
	}

	public int pontosReparoGratuitosUtilizados() {
		return pontosReparoGratuitosUtilizados;
	}

	/**
	 * Acumula pontos de reparo gratuitos usados na ação; valores não positivos são
	 * ignorados.
	 *
	 * @param pontos quantidade de pontos a acumular
	 */
	public void registrarPontosReparoGratuitos(int pontos) {
		if (pontos > 0) {
			pontosReparoGratuitosUtilizados += pontos;
		}
	}

	public boolean vendasBloqueadas() {
		return vendasBloqueadas;
	}

	public boolean preferirOuroEnterrado() {
		return preferirOuroEnterrado;
	}

	public void definirPreferirOuroEnterrado(boolean preferir) {
		this.preferirOuroEnterrado = preferir;
	}

	/** Bloqueia novas vendas nesta ação (ex.: após a troca de demanda do porto). */
	public void bloquearVendas() {
		vendasBloqueadas = true;
	}

	public boolean ofertaRerrolada() {
		return ofertaRerrolada;
	}

	/** Marca que a oferta secreta já foi rerrolada nesta ação. */
	public void marcarOfertaRerrolada() {
		ofertaRerrolada = true;
	}

	/** Indica se existe uma consulta de compra secreta aberta aguardando escolha. */
	public boolean compraEmAndamento() {
		return ofertaAberta != null;
	}

	/**
	 * Abre a consulta de compra secreta com os itens ofertados.
	 *
	 * @param itens itens da consulta (obrigatório)
	 * @throws IllegalStateException quando já existe uma consulta aberta
	 */
	public void abrirOferta(List<ItemOferta> itens) {
		Objects.requireNonNull(itens, "oferta é obrigatória");
		if (ofertaAberta != null) {
			throw new IllegalStateException("Já existe consulta de compra aberta");
		}
		ofertaAberta = List.copyOf(itens);
	}

	/** Itens da consulta de compra aberta, se houver. */
	public Optional<List<ItemOferta>> ofertaAberta() {
		return Optional.ofNullable(ofertaAberta).map(List::copyOf);
	}

	/**
	 * Encerra a consulta de compra e devolve seus itens; sem consulta aberta
	 * devolve lista vazia.
	 */
	public List<ItemOferta> fecharOferta() {
		List<ItemOferta> itens = ofertaAberta == null ? List.of() : new ArrayList<>(ofertaAberta);
		ofertaAberta = null;
		return itens;
	}

	/** Compõe a chave de atividade do estaleiro para o serviço informado. */
	public static String chaveEstaleiro(String servico) {
		return ATIVIDADE_ESTALEIRO + ":" + (servico == null ? "" : servico);
	}
}
