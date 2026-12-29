package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoPorto;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ComissarioDeBordo;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

/**
 * Tela dedicada de venda de mercadorias no porto. Agrupa as cargas do porão
 * por mercadoria, destaca as que estão em demanda local (6 ouros) e envia a
 * venda ao confirmar; a confirmação aplicada ou o cancelamento voltam ao
 * tabuleiro.
 */
final class TelaVendaMercadoria extends TelaComercioPorto {

	private static final long serialVersionUID = 1L;
	private static final int LARGURA_CARTAO = 260;
	private static final int ALTURA_CARTAO = 310;
	private static final int COLUNAS = 4;

	record GrupoVenda(String chave, String mercadoria, String nome, List<String> ids, boolean emDemanda) {
	}

	static boolean temMercadoriaParaVender(ObjetoApresentacao payload) {
		if (payload == null) {
			return false;
		}
		return temMercadoriaParaVenderNaVisao(
				payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty()));
	}

	static boolean temMercadoriaParaVenderNaVisao(ObjetoApresentacao visaoPrivada) {
		if (visaoPrivada == null) {
			return false;
		}
		ObjetoApresentacao recursos = visaoPrivada.getObject("recursos")
				.orElse(ObjetoApresentacao.empty());
		String cargaEspecialId = recursos.getObject("missao")
				.flatMap(missao -> missao.getString("cargaEspecialId"))
				.map(String::trim).orElse("");
		ListaApresentacao carga = recursos.getArray("carga").orElse(ListaApresentacao.empty());
		List<String> ids = new ArrayList<>();
		for (ValorApresentacao valor : carga.values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				String id = objeto.getString("id").orElse("");
				if (!id.isBlank() && !id.equals(cargaEspecialId)) {
					ids.add(id);
				}
			} else if (valor instanceof TextoApresentacao texto) {
				if (!texto.value().isBlank() && !texto.value().equals(cargaEspecialId)) {
					ids.add(texto.value());
				}
			} else if (valor != null && !"null".equals(String.valueOf(valor.toJavaObject()))) {
				String id = String.valueOf(valor.toJavaObject());
				if (!id.equals(cargaEspecialId)) {
					ids.add(id);
				}
			}
		}
		return PrevisaoPorto.temMercadoriaParaVender(ids);
	}

	private final List<GrupoVenda> grupos = new ArrayList<>();
	private final Map<String, Integer> selecao = new LinkedHashMap<>();
	private final Map<String, CartaoVenda> cartoes = new LinkedHashMap<>();
	private final JPanel areaCartoes = new JPanel(new BorderLayout());
	private final JPanel painelCartoes = new JPanel();
	private final JPanel painelMensagem = new JPanel();
	private final JScrollPane rolagemCartoes;
	private final PainelPreparo painelPreparo = new PainelPreparo();
	private final PainelResumoVenda painelResumo = new PainelResumoVenda();
	private String assinatura = "";
	private boolean contrabandoDisponivel = false;
	private boolean motimDisponivel = false;
	private boolean comissarioDisponivel = false;
	private int bonusVendaMissaoPorCarta = 0;
	private String nomeMissaoBonus = "";
	private String efeitoAtivoMissaoBonus = "";
	private String motivoVendaInelegivel = "";
	private Set<String> cargasVendaElegiveis = Set.of();
	private Set<String> cargasVendaInelegiveis = Set.of();
	private boolean substituiPrecoMissao = false;
	private String origemVendaElegivel = "";
	private String localVendaElegivel = "";

	TelaVendaMercadoria(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte, Runnable aoVoltar) {
		super(catalogo, enviador, fonte, aoVoltar, "CONFIRMAR VENDA");
		painelCartoes.setOpaque(false);
		rolagemCartoes = new JScrollPane(painelCartoes);
		rolagemCartoes.setBorder(null);
		rolagemCartoes.setOpaque(false);
		rolagemCartoes.getViewport().setOpaque(false);
		rolagemCartoes.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagemCartoes.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		rolagemCartoes.getVerticalScrollBar().setUnitIncrement(16);

		areaCartoes.setOpaque(false);
		areaCartoes.add(rolagemCartoes, BorderLayout.CENTER);

		painelMensagem.setLayout(new BoxLayout(painelMensagem, BoxLayout.Y_AXIS));
		painelMensagem.setOpaque(false);

		JLabel legenda = new JLabel(textoLegenda(), SwingConstants.CENTER);
		legenda.setFont(EstiloComercioPorto.fonte(Font.ITALIC, 12f));
		legenda.setForeground(new Color(0xE2D3B2));

		JPanel centro = new JPanel(new BorderLayout(0, 4));
		centro.setOpaque(false);
		centro.add(areaCartoes, BorderLayout.CENTER);
		centro.add(legenda, BorderLayout.SOUTH);
		definirCentro(centro);

		JPanel rodape = new JPanel(new BorderLayout(16, 0));
		rodape.setOpaque(false);
		rodape.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
		painelPreparo.setPreferredSize(new Dimension(420, 142));
		painelResumo.setPreferredSize(new Dimension(600, 204));
		rodape.add(painelPreparo, BorderLayout.WEST);
		rodape.add(painelResumo, BorderLayout.CENTER);
		definirRodape(rodape);
		atualizarSelecaoUI();
	}

	@Override
	protected boolean ehTelaCompra() {
		return false;
	}

	@Override
	protected String textoLegenda() {
		return "Vender qualquer quantidade custa 1 Ação de porto  •  Mercadorias em demanda valem 6 Ouro e 3+ dão glória  •  Confirmar retorna ao tabuleiro";
	}

	@Override
	protected void aoAtualizar() {
		contrabandoDisponivel = possuiCartaEfeito(recursos, EfeitoCarta.CONTRABANDO);
		motimDisponivel = possuiCartaEfeito(recursos, EfeitoCarta.MOTIM);
		comissarioDisponivel = possuiEspecialista(recursos, TipoEspecialista.COMISSARIO_DE_BORDO.name());
		lerMissaoVenda();
		List<GrupoVenda> novos = montarGrupos();
		String novaAssinatura = assinatura(novos);
		boolean mudou = !novaAssinatura.equals(assinatura);
		grupos.clear();
		grupos.addAll(novos);
		assinatura = novaAssinatura;
		ajustarSelecao();
		if (mudou) {
			reconstruirCartoes();
		}
		atualizarSelecaoUI();
		atualizarAreaCartoes();
	}

	private void lerMissaoVenda() {
		ObjetoApresentacao missao = recursos.getObject("missao").orElse(null);
		if (missao == null) {
			bonusVendaMissaoPorCarta = 0;
			nomeMissaoBonus = "";
			efeitoAtivoMissaoBonus = "";
			motivoVendaInelegivel = "";
			cargasVendaElegiveis = Set.of();
			cargasVendaInelegiveis = Set.of();
			substituiPrecoMissao = false;
			origemVendaElegivel = "";
			localVendaElegivel = "";
			return;
		}
		bonusVendaMissaoPorCarta = missao.getNumber("bonusVendaPorCarta")
				.map(valor -> valor.intValue()).orElse(0);
		nomeMissaoBonus = missao.getString("nome").map(String::trim).orElse("");
		efeitoAtivoMissaoBonus = missao.getString("efeitoAtivoTexto").map(String::trim).orElse("");
		motivoVendaInelegivel = missao.getString("motivoVendaInelegivel").map(String::trim).orElse("");
		cargasVendaElegiveis = lerIdsMissao(missao, "cargasVendaElegiveis");
		cargasVendaInelegiveis = lerIdsMissao(missao, "cargasVendaInelegiveis");
		substituiPrecoMissao = missao.getBoolean("substituiPrecoVenda").orElse(false);
		origemVendaElegivel = missao.getString("origemVendaElegivel").map(String::trim).orElse("");
		localVendaElegivel = missao.getString("localVendaElegivel").map(String::trim).orElse("");
	}

	private static Set<String> lerIdsMissao(ObjetoApresentacao missao, String chave) {
		Set<String> ids = new LinkedHashSet<>();
		for (ValorApresentacao valor : missao.getArray(chave).orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof TextoApresentacao texto) {
				if (!texto.value().isBlank()) {
					ids.add(texto.value().trim());
				}
			} else if (valor != null && !"null".equals(String.valueOf(valor.toJavaObject()))) {
				String id = String.valueOf(valor.toJavaObject()).trim();
				if (!id.isBlank()) {
					ids.add(id);
				}
			}
		}
		return Set.copyOf(ids);
	}

	private List<GrupoVenda> montarGrupos() {
		String cargaEspecialId = cargaEspecialId();
		Map<String, List<CargaUi>> porChave = new LinkedHashMap<>();
		for (CargaUi item : carga) {
			if (!cargaEspecialId.isBlank() && cargaEspecialId.equals(item.id())) {
				continue;
			}
			String mercadoria = item.mercadoria() == null ? "" : item.mercadoria();
			porChave.computeIfAbsent(normalizar(mercadoria), chave -> new ArrayList<>()).add(item);
		}
		String demanda = normalizar(demandaMercadoria);
		List<GrupoVenda> lista = new ArrayList<>();
		for (Map.Entry<String, List<CargaUi>> entrada : porChave.entrySet()) {
			List<CargaUi> itens = entrada.getValue();
			String mercadoria = itens.get(0).mercadoria();
			String nome = TokensCarga.nome(mercadoria);
			if (nome == null || nome.isBlank()) {
				nome = "Carga ?";
			}
			boolean emDemanda = !demanda.isBlank() && !entrada.getKey().isBlank()
					&& demanda.equals(entrada.getKey());
			List<String> ids = itens.stream().map(CargaUi::id).toList();
			lista.add(new GrupoVenda(entrada.getKey(), mercadoria, nome, ids, emDemanda));
		}
		return lista;
	}

	private static String assinatura(List<GrupoVenda> lista) {
		StringBuilder builder = new StringBuilder();
		for (GrupoVenda grupo : lista) {
			builder.append(grupo.chave()).append('=').append(String.join(",", grupo.ids())).append(';');
		}
		return builder.toString();
	}

	private static String normalizar(String valor) {
		if (valor == null) {
			return "";
		}
		String semAcento = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return semAcento.trim().toLowerCase(Locale.ROOT);
	}

	private void ajustarSelecao() {
		List<String> chaves = grupos.stream().map(GrupoVenda::chave).toList();
		selecao.keySet().retainAll(chaves);
		for (GrupoVenda grupo : grupos) {
			int quantidade = Math.min(selecao.getOrDefault(grupo.chave(), 0), grupo.ids().size());
			selecao.put(grupo.chave(), Math.max(0, quantidade));
		}
	}

	private void reconstruirCartoes() {
		painelCartoes.removeAll();
		cartoes.clear();
		if (grupos.isEmpty()) {
			painelCartoes.setPreferredSize(new Dimension(0, 0));
			painelCartoes.revalidate();
			return;
		}
		int linhas = Math.max(1, (int) Math.ceil(grupos.size() / (double) COLUNAS));
		painelCartoes.setLayout(new GridLayout(linhas, COLUNAS, 16, 14));
		painelCartoes.setBorder(BorderFactory.createEmptyBorder(6, 28, 6, 28));
		for (GrupoVenda grupo : grupos) {
			CartaoVenda cartao = new CartaoVenda(grupo);
			cartoes.put(grupo.chave(), cartao);
			painelCartoes.add(cartao);
		}
		int largura = COLUNAS * LARGURA_CARTAO + (COLUNAS - 1) * 16 + 56;
		int altura = linhas * ALTURA_CARTAO + (linhas - 1) * 14 + 12;
		painelCartoes.setPreferredSize(new Dimension(largura, altura));
		painelCartoes.revalidate();
		painelCartoes.repaint();
	}

	private void atualizarAreaCartoes() {
		areaCartoes.removeAll();
		if (motivoVendaIndisponivel().isBlank() && !grupos.isEmpty()) {
			areaCartoes.add(rolagemCartoes, BorderLayout.CENTER);
		} else {
			montarMensagem();
			areaCartoes.add(painelMensagem, BorderLayout.CENTER);
		}
		areaCartoes.revalidate();
		areaCartoes.repaint();
	}

	private void montarMensagem() {
		painelMensagem.removeAll();
		String texto;
		String motivo = motivoVendaIndisponivel();
		if (!motivo.isBlank()) {
			texto = motivo;
		} else if (grupos.isEmpty() && poraoOcupadoPorCargaEspecialMissao()) {
			String cargaEspecial = cargaEspecialMissaoNome.isBlank() ? "carga especial da missão"
					: cargaEspecialMissaoNome;
			String missao = missaoAtivaNome.isBlank() ? "" : " (" + missaoAtivaNome + ")";
			texto = "O porão está ocupado por " + cargaEspecial + missao
					+ ": toda a capacidade está reservada à missão e não há mercadorias para vender.";
		} else if (grupos.isEmpty() && !carga.isEmpty()) {
			String cargaEspecial = cargaEspecialMissaoNome.isBlank() ? "carga especial da missão"
					: cargaEspecialMissaoNome;
			String missao = missaoAtivaNome.isBlank() ? "" : " (" + missaoAtivaNome + ")";
			texto = "O porão contém " + cargaEspecial + missao
					+ ": essa carga não pode ser vendida. Conclua ou devolva a missão para liberar o espaço.";
		} else if (grupos.isEmpty()) {
			texto = "Seu porão está vazio — não há mercadorias para vender neste porto.";
		} else {
			texto = "Escolha as mercadorias do porão e confirme a venda.";
		}
		JLabel mensagem = new JLabel(texto, SwingConstants.CENTER);
		mensagem.setFont(EstiloComercioPorto.fonte(Font.BOLD, 17f));
		mensagem.setForeground(EstiloComercioPorto.CREME);
		mensagem.setAlignmentX(Component.CENTER_ALIGNMENT);
		painelMensagem.add(Box.createVerticalGlue());
		painelMensagem.add(mensagem);
		painelMensagem.add(Box.createVerticalGlue());
		painelMensagem.revalidate();
	}

	private String motivoVendaIndisponivel() {
		return PrevisaoPorto.venda(contextoOperacaoPorto()).motivoOuVazio();
	}

	private String cargaEspecialId() {
		return recursos.getObject("missao")
				.flatMap(missao -> missao.getString("cargaEspecialId"))
				.map(String::trim).orElse("");
	}

	private boolean podeVender() {
		return motivoVendaIndisponivel().isBlank();
	}

	private void atualizarSelecaoUI() {
		for (CartaoVenda cartao : cartoes.values()) {
			cartao.atualizarEstado();
		}
		painelPreparo.repaint();
		painelResumo.atualizar();
		botaoConfirmar.setEnabled(podeVender() && !grupos.isEmpty() && totalSelecionado() > 0);
		botaoConfirmar.setToolTipText(botaoConfirmar.isEnabled()
				? "Confirma a venda das mercadorias selecionadas"
				: "Selecione mercadorias para vender");
	}

	void alterarQuantidade(GrupoVenda grupo, int delta) {
		if (grupo == null) {
			return;
		}
		String motivo = motivoVendaIndisponivel();
		if (!motivo.isBlank()) {
			mostrarErro(motivo);
			return;
		}
		int atual = selecao.getOrDefault(grupo.chave(), 0);
		int novo = Math.max(0, atual + delta);
		if (novo > grupo.ids().size()) {
			mostrarErro("Só há " + grupo.ids().size() + " unidade(s) de " + grupo.nome() + " no porão.");
			return;
		}
		selecao.put(grupo.chave(), novo);
		atualizarSelecaoUI();
	}

	@Override
	protected void confirmar() {
		String motivo = motivoVendaIndisponivel();
		if (!motivo.isBlank()) {
			mostrarErro(motivo);
			return;
		}
		List<String> ids = idsSelecionados();
		if (ids.isEmpty()) {
			mostrarErro("Selecione ao menos uma mercadoria para vender.");
			return;
		}
		enviar(new EventoJogo.Vender(ids), "Vender cargas");
	}

	private int totalSelecionado() {
		int total = 0;
		for (GrupoVenda grupo : grupos) {
			total += selecao.getOrDefault(grupo.chave(), 0);
		}
		return total;
	}

	int precoUnitario(GrupoVenda grupo) {
		if (grupo == null) {
			return 0;
		}
		return PrevisaoPorto.precoVendaUnitario(grupo.emDemanda());
	}

	int totalVenda() {
		int total = 0;
		for (GrupoVenda grupo : grupos) {
			total += totalGrupoSelecionado(grupo);
		}
		return total;
	}

	private int precoCartaSelecionada(String id, boolean emDemanda) {
		if (substituiPrecoMissao && bonusVendaMissaoPorCarta > 0 && cargasVendaElegiveis.contains(id)) {
			return bonusVendaMissaoPorCarta;
		}
		return PrevisaoPorto.precoVendaUnitario(emDemanda);
	}

	private int totalGrupoSelecionado(GrupoVenda grupo) {
		if (grupo == null) {
			return 0;
		}
		int quantidade = Math.min(selecao.getOrDefault(grupo.chave(), 0), grupo.ids().size());
		int total = 0;
		for (int i = 0; i < quantidade; i++) {
			total += precoCartaSelecionada(grupo.ids().get(i), grupo.emDemanda());
		}
		return total;
	}

	private boolean selecionouDemanda() {
		for (GrupoVenda grupo : grupos) {
			if (!grupo.emDemanda()) {
				continue;
			}
			int quantidade = Math.min(selecao.getOrDefault(grupo.chave(), 0), grupo.ids().size());
			for (int i = 0; i < quantidade; i++) {
				String id = grupo.ids().get(i);
				if (!(substituiPrecoMissao && bonusVendaMissaoPorCarta > 0
						&& cargasVendaElegiveis.contains(id))) {
					return true;
				}
			}
		}
		return false;
	}

	private List<String> idsSelecionados() {
		List<String> ids = new ArrayList<>();
		for (GrupoVenda grupo : grupos) {
			int quantidade = selecao.getOrDefault(grupo.chave(), 0);
			for (int i = 0; i < quantidade && i < grupo.ids().size(); i++) {
				ids.add(grupo.ids().get(i));
			}
		}
		return ids;
	}

	String resumoItens() {
		List<String> partes = new ArrayList<>();
		for (GrupoVenda grupo : grupos) {
			int quantidade = selecao.getOrDefault(grupo.chave(), 0);
			if (quantidade > 0) {
				partes.add(quantidade + "x " + grupo.nome() + " (+"
						+ totalGrupoSelecionado(grupo) + " Ouro)");
			}
		}
		return partes.isEmpty() ? "Nenhuma mercadoria selecionada." : String.join("  •  ", partes);
	}

	String resumoBonus() {
		return selecionouDemanda() ? "Bônus de Demanda Incluído" : " ";
	}

	String resumoMissao() {
		if (bonusVendaMissaoPorCarta <= 0 || nomeMissaoBonus.isBlank()) {
			return " ";
		}
		StringBuilder texto = new StringBuilder(nomeMissaoBonus);
		if (substituiPrecoMissao) {
			texto.append(": ").append(bonusVendaMissaoPorCarta).append(" Ouro por carta elegível");
			if (!origemVendaElegivel.isBlank() || !localVendaElegivel.isBlank()) {
				texto.append(" (").append(origemVendaElegivel);
				if (!localVendaElegivel.isBlank()) {
					texto.append(" → ").append(localVendaElegivel);
				}
				texto.append(')');
			}
		} else {
			texto.append(": +").append(bonusVendaMissaoPorCarta).append(" Ouro por carta elegível");
		}
		if (!motivoVendaInelegivel.isBlank()) {
			texto.append(" • ").append(motivoVendaInelegivel);
		}
		return texto.toString();
	}

	int bonusMissaoSelecionado() {
		if (bonusVendaMissaoPorCarta <= 0 || substituiPrecoMissao) {
			return 0;
		}
		int total = 0;
		for (String id : idsSelecionados()) {
			if (cargasVendaElegiveis.contains(id)) {
				total += bonusVendaMissaoPorCarta;
			}
		}
		return total;
	}

	private int contarIdsNoGrupo(GrupoVenda grupo, Set<String> ids) {
		int total = 0;
		for (String id : grupo.ids()) {
			if (ids.contains(id)) {
				total++;
			}
		}
		return total;
	}

	String detalhePreco(GrupoVenda grupo) {
		String base = grupo.emDemanda() ? "(Preço Base: 3 + Bônus: 3)" : "(Preço Base: 3)";
		if (bonusVendaMissaoPorCarta <= 0) {
			return base;
		}
		int elegiveis = contarIdsNoGrupo(grupo, cargasVendaElegiveis);
		int inelegiveis = contarIdsNoGrupo(grupo, cargasVendaInelegiveis);
		if (elegiveis <= 0 && inelegiveis <= 0) {
			return base;
		}
		if (substituiPrecoMissao) {
			String origem = origemVendaElegivel;
			if (!localVendaElegivel.isBlank()) {
				origem = origem.isBlank() ? localVendaElegivel : origem + " → " + localVendaElegivel;
			}
			if (elegiveis > 0 && inelegiveis == 0) {
				return "(" + bonusVendaMissaoPorCarta + " Ouro por carta — " + nomeMissaoBonus
						+ (origem.isBlank() ? "" : ": " + origem) + ")";
			}
			if (elegiveis == 0) {
				return "(Sem preço especial: " + (motivoVendaInelegivel.isBlank() ? "carga não elegível"
						: motivoVendaInelegivel) + ")";
			}
			return "(" + elegiveis + " carta(s) a " + bonusVendaMissaoPorCarta + " Ouro ("
					+ nomeMissaoBonus + (origem.isBlank() ? "" : ": " + origem) + "); "
					+ inelegiveis + " ao preço normal)";
		}
		if (elegiveis > 0 && inelegiveis == 0) {
			return "(Preço Base: " + (grupo.emDemanda() ? 6 : 3) + " + Missão: +"
					+ bonusVendaMissaoPorCarta + ")";
		}
		if (elegiveis == 0) {
			return "(Sem bônus: " + (motivoVendaInelegivel.isBlank() ? "carga não elegível"
					: motivoVendaInelegivel) + ")";
		}
		return "(" + elegiveis + " carta(s) +" + bonusVendaMissaoPorCarta + "; "
				+ inelegiveis + " sem bônus)";
	}

	String resumoContrabando() {
		return contrabandoDisponivel && podeVender()
				? "Contrabando disponível: teste de Influência; +2 Ouros por sucesso × carga; falha perde o ouro de uma carga vendida."
				: " ";
	}

	boolean contrabandoDisponivel() {
		return contrabandoDisponivel;
	}

	String resumoMotim() {
		return motimDisponivel && podeVender()
				? "Motim disponível: ao receber 12+ Ouros de ouro base, escolha pagar 5 Ouros ou testar Liderança."
				: " ";
	}

	boolean motimDisponivel() {
		return motimDisponivel;
	}

	String resumoComissario() {
		return comissarioDisponivel && podeVender()
				? "Bônus do Comissário de bordo: +" + ComissarioDeBordo.BONUS_POR_VENDA
						+ " Ouros por venda."
				: " ";
	}

	boolean comissarioDisponivel() {
		return comissarioDisponivel;
	}

	int bonusComissario() {
		return comissarioDisponivel && podeVender() && totalSelecionado() > 0
				? ComissarioDeBordo.BONUS_POR_VENDA
				: 0;
	}

	private static boolean possuiEspecialista(ObjetoApresentacao recursos, String tipo) {
		if (recursos == null) {
			return false;
		}
		for (ValorApresentacao valor : recursos.getArray("especialistas")
				.orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao objeto)) {
				continue;
			}
			String tipoEspecialista = objeto.getString("tipo").orElse("");
			if (tipoEspecialista.isBlank()) {
				tipoEspecialista = objeto.getString("efeitoCodigo").orElse("");
			}
			if (tipo.equalsIgnoreCase(tipoEspecialista)) {
				return true;
			}
		}
		return false;
	}

	private static boolean possuiCartaEfeito(ObjetoApresentacao recursos, String efeitoAlvo) {
		if (recursos == null || efeitoAlvo == null || efeitoAlvo.isBlank()) {
			return false;
		}
		for (String chave : List.of("cartasGloria", "cartas")) {
			for (ValorApresentacao valor : recursos.getArray(chave)
					.orElse(ListaApresentacao.empty()).values()) {
				if (!(valor instanceof ObjetoApresentacao objeto)) {
					continue;
				}
				String efeito = objeto.getString("efeitoCodigo").orElse("");
				if (efeito.isBlank()) {
					efeito = objeto.getObject("detalhes")
							.flatMap(detalhes -> detalhes.getString("efeitoCodigo")).orElse("");
				}
				if (efeitoAlvo.equals(efeito)) {
					return true;
				}
			}
		}
		return false;
	}

	String resumoValores() {
		int total = totalVenda() + bonusComissario() + bonusMissaoSelecionado();
		return "Total a Receber: +" + total + " Ouro  •  Novo Saldo: "
				+ EstiloComercioPorto.numero(ouro + total) + " Ouro";
	}

	List<GrupoVenda> grupos() {
		return List.copyOf(grupos);
	}

	int quantidadeSelecionada(GrupoVenda grupo) {
		return grupo == null ? 0 : selecao.getOrDefault(grupo.chave(), 0);
	}

	private final class CartaoVenda extends JPanel {

		private static final long serialVersionUID = 1L;
		private final transient GrupoVenda grupo;
		private final EstiloComercioPorto.BotaoPorto botaoMenos = new EstiloComercioPorto.BotaoPorto("-",
				false, true);
		private final EstiloComercioPorto.BotaoPorto botaoMais = new EstiloComercioPorto.BotaoPorto("+",
				false, true);
		private final EstiloComercioPorto.BotaoPorto botaoVender = new EstiloComercioPorto.BotaoPorto(
				"VENDER", true);
		private final JLabel quantidadeLabel = new JLabel("0", SwingConstants.CENTER);

		CartaoVenda(GrupoVenda grupo) {
			this.grupo = grupo;
			setLayout(null);
			setOpaque(false);
			setPreferredSize(new Dimension(LARGURA_CARTAO, ALTURA_CARTAO));
			setMinimumSize(new Dimension(200, 260));
			botaoMenos.setName("venderMenos");
			botaoMais.setName("venderMais");
			botaoVender.setName("venderCarta");
			quantidadeLabel.setName("venderQuantidade");
			quantidadeLabel.setOpaque(false);
			quantidadeLabel.setForeground(EstiloComercioPorto.CREME);
			quantidadeLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
			botaoMenos.addActionListener(evento -> alterarQuantidade(grupo, -1));
			botaoMais.addActionListener(evento -> alterarQuantidade(grupo, 1));
			botaoVender.addActionListener(evento -> alterarQuantidade(grupo, 1));
			add(botaoMenos);
			add(quantidadeLabel);
			add(botaoMais);
			add(botaoVender);
		}

		@Override
		public void doLayout() {
			int largura = getWidth();
			int altura = getHeight();
			int inicio = largura / 2 - 54;
			int yQuantidade = altura - 86;
			botaoMenos.setBounds(inicio, yQuantidade, 28, 26);
			quantidadeLabel.setBounds(inicio + 32, yQuantidade, 44, 26);
			botaoMais.setBounds(inicio + 80, yQuantidade, 28, 26);
			botaoVender.setBounds(largura / 2 - 70, altura - 46, 140, 30);
		}

		void atualizarEstado() {
			int quantidade = selecao.getOrDefault(grupo.chave(), 0);
			quantidadeLabel.setText(String.valueOf(quantidade));
			boolean pode = podeVender();
			botaoMenos.setEnabled(pode && quantidade > 0);
			botaoMais.setEnabled(pode && quantidade < grupo.ids().size());
			botaoVender.setEnabled(pode && quantidade < grupo.ids().size());
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			EstiloComercioPorto.pintarCartaoEscuro(g2, largura, altura, grupo.emDemanda());
			int centroX = largura / 2;

			Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 17f);
			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.CREME);
			String nome = grupo.nome().toUpperCase(Locale.ROOT);
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, nome, fonteNome, largura - 24), centroX, 28);

			String selo = grupo.emDemanda() ? "DEMANDA" : "PREÇO NORMAL";
			Font fonteSelo = EstiloComercioPorto.fonteSans(Font.BOLD, 10f);
			g2.setFont(fonteSelo);
			FontMetrics fmSelo = g2.getFontMetrics();
			int larguraSelo = fmSelo.stringWidth(selo) + 20;
			int xSelo = centroX - larguraSelo / 2;
			RoundRectangle2D badge = new RoundRectangle2D.Double(xSelo, 38, larguraSelo, 20, 10, 10);
			if (grupo.emDemanda()) {
				g2.setColor(new Color(0xD8A83C));
				g2.fill(badge);
				g2.setColor(new Color(0x2A1808));
			} else {
				g2.setColor(new Color(0x20343B));
				g2.fill(badge);
				g2.setColor(new Color(0xC9B891));
			}
			g2.setStroke(new BasicStroke(1f));
			g2.draw(badge);
			EstiloComercioPorto.textoCentralizado(g2, selo, centroX, 52);

			int token = Math.min(88, Math.max(54, altura / 3));
			EstiloComercioPorto.desenharToken(g2, grupo.mercadoria(), centroX - token / 2, 64, token);

			if (grupo.emDemanda()) {
				pintarSeloEmDemanda(g2, centroX);
			}

			int preco = precoUnitario(grupo);
			String precoTexto = preco + " OURO";
			Font fontePreco = EstiloComercioPorto.fonte(Font.BOLD, 18f);
			g2.setFont(fontePreco);
			FontMetrics fmPreco = g2.getFontMetrics();
			int larguraPreco = fmPreco.stringWidth(precoTexto);
			int inicioPreco = centroX - (larguraPreco + 22) / 2;
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			g2.drawString(precoTexto, inicioPreco, 184);
			EstiloComercioPorto.desenharMoeda(g2, inicioPreco + larguraPreco + 12, 178, 7);

			String detalhe = detalhePreco(grupo);
			Font fonteDetalhe = EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f);
			g2.setFont(fonteDetalhe);
			g2.setColor(new Color(0xC8B994));
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, detalhe, fonteDetalhe, largura - 20), centroX, 196);

			Font fonteDisp = EstiloComercioPorto.fonteSans(Font.BOLD, 11.5f);
			g2.setFont(fonteDisp);
			g2.setColor(EstiloComercioPorto.CREME);
			EstiloComercioPorto.textoCentralizado(g2, "Disponível: " + grupo.ids().size(), centroX,
					altura - 96);

			RoundRectangle2D caixa = new RoundRectangle2D.Double(centroX - 22, altura - 86, 44, 26, 6, 6);
			g2.setColor(new Color(0x0B1317));
			g2.fill(caixa);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1f));
			g2.draw(caixa);
			g2.dispose();
		}

		private void pintarSeloEmDemanda(Graphics2D g2, int centroX) {
			int x = Math.max(10, centroX - LARGURA_CARTAO / 2 + 12);
			int y = 88;
			Ellipse2D selo = new Ellipse2D.Double(x, y, 52, 52);
			g2.setColor(EstiloComercioPorto.cor(0x8A6A1E, 220));
			g2.fill(selo);
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			g2.setStroke(new BasicStroke(1.6f));
			g2.draw(selo);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 10f));
			g2.setColor(new Color(0xFFF3C9));
			g2.drawString("EM", x + 15, y + 22);
			g2.drawString("DEMANDA", x + 5, y + 36);
		}
	}

	private final class PainelPreparo extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelPreparo() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			g2.setColor(EstiloComercioPorto.CREME);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
			g2.drawString("PREPARANDO PARA VENDER:", 6, 20);
			List<GrupoVenda> selecionados = new ArrayList<>();
			for (GrupoVenda grupo : grupos) {
				if (selecao.getOrDefault(grupo.chave(), 0) > 0) {
					selecionados.add(grupo);
				}
			}
			if (selecionados.isEmpty()) {
				g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12f));
				g2.setColor(new Color(0xD8C9A8));
				g2.drawString("Nenhuma mercadoria selecionada.", 8, 64);
				g2.dispose();
				return;
			}
			int total = Math.min(selecionados.size(), 4);
			int larguraItem = Math.min(104, Math.max(64, (largura - 12) / Math.max(1, total)));
			int y = 32;
			int alturaItem = Math.max(70, altura - y - 6);
			for (int i = 0; i < total; i++) {
				GrupoVenda grupo = selecionados.get(i);
				int x = 6 + i * larguraItem;
				RoundRectangle2D slot = new RoundRectangle2D.Double(x, y, larguraItem - 8, alturaItem, 8, 8);
				g2.setColor(EstiloComercioPorto.cor(0x120A05, 150));
				g2.fill(slot);
				g2.setColor(EstiloComercioPorto.OURO_ESCURO);
				g2.setStroke(new BasicStroke(1.2f));
				g2.draw(slot);
				int token = Math.min(48, Math.max(24, larguraItem - 30));
				EstiloComercioPorto.desenharToken(g2, grupo.mercadoria(),
						x + (larguraItem - 8 - token) / 2, y + 4, token);
				g2.setColor(EstiloComercioPorto.CREME);
				Font fonte = EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f);
				g2.setFont(fonte);
				String rotulo = grupo.nome() + " (" + selecao.getOrDefault(grupo.chave(), 0) + ")";
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, rotulo, fonte, larguraItem - 12),
						x + (larguraItem - 8) / 2, y + alturaItem - 8);
			}
			g2.dispose();
		}
	}

	private final class PainelResumoVenda extends JPanel {

		private static final long serialVersionUID = 1L;
		private final JLabel itensLabel = new JLabel("Nenhuma mercadoria selecionada.", SwingConstants.CENTER);
		private final JLabel bonusLabel = new JLabel(" ", SwingConstants.CENTER);
		private final JLabel missaoLabel = new JLabel(" ", SwingConstants.CENTER);
		private final JLabel comissarioLabel = new JLabel(" ", SwingConstants.CENTER);
		private final JLabel contrabandoLabel = new JLabel(" ", SwingConstants.CENTER);
		private final JLabel motimLabel = new JLabel(" ", SwingConstants.CENTER);
		private final JLabel valoresLabel = new JLabel(" ", SwingConstants.CENTER);

		PainelResumoVenda() {
			setOpaque(false);
			setLayout(new BorderLayout(0, 2));
			setBorder(BorderFactory.createEmptyBorder(11, 22, 9, 22));
			JLabel titulo = new JLabel("RESUMO DA VENDA:", SwingConstants.CENTER);
			titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 16f));
			titulo.setForeground(EstiloComercioPorto.TINTA);
			titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
			itensLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12.5f));
			itensLabel.setForeground(EstiloComercioPorto.TINTA);
			itensLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			bonusLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
			bonusLabel.setForeground(new Color(0x8A5A12));
			bonusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			missaoLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
			missaoLabel.setForeground(new Color(0x6B2E12));
			missaoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			comissarioLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
			comissarioLabel.setForeground(new Color(0x8A5A12));
			comissarioLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			contrabandoLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
			contrabandoLabel.setForeground(new Color(0x7A2E12));
			contrabandoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			motimLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
			motimLabel.setForeground(new Color(0x7A2E12));
			motimLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			valoresLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
			valoresLabel.setForeground(EstiloComercioPorto.TINTA_SUAVE);
			valoresLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			JPanel textos = new JPanel();
			textos.setOpaque(false);
			textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
			textos.add(titulo);
			textos.add(Box.createVerticalStrut(2));
			textos.add(itensLabel);
			textos.add(Box.createVerticalStrut(1));
			textos.add(bonusLabel);
			textos.add(Box.createVerticalStrut(1));
			textos.add(missaoLabel);
			textos.add(Box.createVerticalStrut(1));
			textos.add(comissarioLabel);
			textos.add(Box.createVerticalStrut(1));
			textos.add(contrabandoLabel);
			textos.add(Box.createVerticalStrut(1));
			textos.add(motimLabel);
			textos.add(Box.createVerticalStrut(1));
			textos.add(valoresLabel);
			add(textos, BorderLayout.CENTER);
			JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
			botoes.setOpaque(false);
			botoes.add(botaoConfirmar);
			botoes.add(botaoVoltar);
			add(botoes, BorderLayout.SOUTH);
		}

		void atualizar() {
			itensLabel.setText(resumoItens());
			bonusLabel.setText(resumoBonus());
			missaoLabel.setText(resumoMissao());
			missaoLabel.setToolTipText(bonusVendaMissaoPorCarta > 0 && !efeitoAtivoMissaoBonus.isBlank()
					? efeitoAtivoMissaoBonus : null);
			comissarioLabel.setText(resumoComissario());
			comissarioLabel.setToolTipText(comissarioDisponivel && podeVender()
					? "Comissário de bordo: cada venda no porto recebe +"
							+ ComissarioDeBordo.BONUS_POR_VENDA
							+ " Ouros extras (uma vez por venda, não por carga); é imune a cartas de "
							+ "glória que afetam sua carga ou ouro (ex.: Malandragem)."
					: null);
			contrabandoLabel.setText(resumoContrabando());
			contrabandoLabel.setToolTipText(contrabandoDisponivel && podeVender()
					? "Contrabando: ao confirmar a venda, você decide testar Influência; cada sucesso soma "
							+ "2 Ouros por carga vendida e, em falha, você perde o ouro da venda de uma das "
							+ "cartas vendidas."
					: null);
			motimLabel.setText(resumoMotim());
			motimLabel.setToolTipText(motimDisponivel && podeVender()
					? "Motim: ao receber 12 ou mais Ouros de ouro base numa venda, você escolhe pagar 5 "
							+ "Ouros ou testar Liderança; em falha, paga 10 Ouros ou o capitão morre."
					: null);
			valoresLabel.setText(resumoValores());
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			EstiloComercioPorto.pintarPergaminho(g2, getWidth(), getHeight());
			g2.dispose();
		}
	}
}
