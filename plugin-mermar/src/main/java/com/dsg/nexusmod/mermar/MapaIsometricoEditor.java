package com.dsg.nexusmod.mermar;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.function.Function;

import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometricoException;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.PoligonoIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.Ponto2D;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.PortoIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.ZonaIsometrica;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Modelo/operações sem Swing do editor de desenvolvimento do layout isométrico
 * ({@code mapa-isometrico.json}).
 *
 * <p>Toda alteração é montada com os records públicos de
 * {@code mermar-apresentacao-isometrica} e validada pela API do módulo
 * ({@link LayoutIsometrico#deGeometria(int, double, double, String, String, String, List, List, MapaCatalogo)});
 * nenhuma regra geométrica é duplicada aqui. O editor acrescenta apenas duas
 * restrições próprias da ferramenta visual: a âncora de zona não pode ficar
 * sobre a fronteira do polígono e o retângulo desenhado do porto (180×135
 * mundo, com pivô base) deve permanecer dentro da zona e do mundo.
 *
 * <p>Operações disponíveis: mover o porto inteiro (âncora + todos os vértices
 * do polígono, preservando forma/tamanho e {@code zonaId}); mover somente a
 * âncora principal da zona (polígono de hit e slots de navio/NPC ficam fixos);
 * mover um handle existente de navio (até 4 slots de jogador por zona) ou NPC
 * (6 slots por zona: 4 nacionalidades + 2 piratas), sem adicionar/remover;
 * mover a âncora do mercador de cada zona ({@code ancoraMercador}, com fallback
 * para {@code ancora}); snap opcional em grade de 10 unidades de mundo (padrão
 * desligado). Movimentos inválidos são recusados sem mutar o estado.
 *
 * <p>Salvar revalida o texto com {@link LayoutIsometrico#deJson(String, MapaCatalogo)},
 * grava a forma canônica {@link LayoutIsometrico#paraJson()}, preserva o
 * arquivo anterior em {@code <arquivo>.bak} (sobrescrevendo o backup anterior),
 * faz troca atômica via temporário no mesmo diretório e, em melhor esforço,
 * copia o JSON para {@code mermar-apresentacao-isometrica/target/classes/...}
 * quando esse diretório de desenvolvimento existir. Recarregar/descartar
 * releem o arquivo salvo e limpam a flag {@code alterado}.
 */
class MapaIsometricoEditor {

	static final Path CAMINHO_RELATIVO = Path.of("mermar-apresentacao-isometrica", "src", "main", "resources",
			"mermar", "isometrico", "mapa-isometrico.json");
	static final String PROPRIEDADE_ARQUIVO = "mermar.mapa.isometrico";
	static final double GRADE_MUNDO = 10.0;
	private static final String SUFIXO_BACKUP = ".bak";
	private static final double EPS_BORDA = 1e-7;

	/**
	 * Visão de uma zona para o editor: metadados do {@code mapa.xml} e
	 * coordenadas atuais lidas do layout validado.
	 */
	final class ZonaEditor {

		private final String id;
		private final String nome;
		private final String porto;
		private final String nacionalidade;
		private final String portoId;
		private final boolean possuiPorto;

		private ZonaEditor(String id) {
			this.id = id;
			ZonaMapa zonaMapa = mapa.porId().get(id);
			this.nome = zonaMapa == null ? id : zonaMapa.nome();
			this.porto = zonaMapa == null ? "" : zonaMapa.porto();
			this.nacionalidade = zonaMapa == null ? "" : zonaMapa.nacao().name();
			this.portoId = mapa.portosPorId().entrySet().stream()
					.filter(entrada -> entrada.getValue().id().equals(id))
					.map(Map.Entry::getKey)
					.findFirst()
					.orElse("");
			this.possuiPorto = !portoId.isBlank();
		}

		String id() {
			return id;
		}

		String nome() {
			return nome;
		}

		String porto() {
			return porto;
		}

		String nacionalidade() {
			return nacionalidade;
		}

		String portoId() {
			return portoId;
		}

		boolean possuiPorto() {
			return possuiPorto;
		}

		double x() {
			return zonaAtual().ancora().x();
		}

		double y() {
			return zonaAtual().ancora().y();
		}

		Double portoX() {
			return portoAtual().map(porto -> porto.ancora().x()).orElse(null);
		}

		Double portoY() {
			return portoAtual().map(porto -> porto.ancora().y()).orElse(null);
		}

		boolean alterada() {
			return zonasAlteradas.contains(id) || portosAlterados.contains(id);
		}

		PoligonoIsometrico poligono() {
			return zonaAtual().poligono();
		}

		List<Ponto2D> ancorasNavio() {
			return zonaAtual().ancorasNavio();
		}

		List<Ponto2D> ancorasNpc() {
			return zonaAtual().ancorasNpc();
		}

		PortoIsometrico portoGeometria() {
			return portoAtual().orElse(null);
		}

		Ponto2D ancoraMercador() {
			return layout.ancoraMercador(id).orElse(zonaAtual().ancora());
		}

		double mercadorX() {
			return ancoraMercador().x();
		}

		double mercadorY() {
			return ancoraMercador().y();
		}

		private ZonaIsometrica zonaAtual() {
			return layout.zona(id)
					.orElseThrow(() -> new IllegalStateException("Zona ausente no layout atual: " + id));
		}

		private Optional<PortoIsometrico> portoAtual() {
			return possuiPorto ? layout.porto(portoId) : Optional.empty();
		}
	}

	private final Path arquivo;
	private final MapaCatalogo mapa;
	private final Set<String> zonasAlteradas = new LinkedHashSet<>();
	private final Set<String> portosAlterados = new LinkedHashSet<>();
	private LayoutIsometrico layout;
	private List<ZonaEditor> zonas = List.of();
	private boolean alterado;
	private boolean snapAtivo;
	private String ultimoErro = "";

	MapaIsometricoEditor(Path arquivo) throws IOException {
		if (arquivo == null) {
			throw new IllegalArgumentException("Arquivo do layout isométrico é obrigatório");
		}
		this.arquivo = arquivo.toAbsolutePath().normalize();
		this.mapa = CatalogoXml.carregar().mapa();
		carregar();
	}

	Path arquivo() {
		return arquivo;
	}

	MapaCatalogo mapa() {
		return mapa;
	}

	LayoutIsometrico layout() {
		return layout;
	}

	List<ZonaEditor> zonas() {
		return List.copyOf(zonas);
	}

	ZonaEditor zona(String id) {
		if (id == null || id.isBlank()) {
			return null;
		}
		String alvo = id.trim();
		for (ZonaEditor zona : zonas) {
			if (zona.id().equalsIgnoreCase(alvo)) {
				return zona;
			}
		}
		return null;
	}

	boolean alterado() {
		return alterado;
	}

	boolean snapAtivo() {
		return snapAtivo;
	}

	/** Liga/desliga o snap em grade de 10 unidades de mundo (padrão desligado). */
	void definirSnapAtivo(boolean snapAtivo) {
		this.snapAtivo = snapAtivo;
	}

	/** Alterna o snap em grade de 10 unidades de mundo. */
	boolean alternarSnap() {
		snapAtivo = !snapAtivo;
		return snapAtivo;
	}

	String ultimoErro() {
		return ultimoErro;
	}

	/**
	 * Recarrega o arquivo do disco usando a carga/validação do módulo isométrico
	 * e descarta qualquer alteração pendente.
	 *
	 * @throws IOException se o arquivo não puder ser lido ou for inválido
	 */
	void carregar() throws IOException {
		try {
			layout = LayoutIsometrico.carregar(arquivo, mapa);
		} catch (LayoutIsometricoException e) {
			throw new IOException("Layout isométrico inválido em " + arquivo + ": " + e.getMessage(), e);
		}
		zonas = criarEditores();
		zonasAlteradas.clear();
		portosAlterados.clear();
		alterado = false;
		ultimoErro = "";
	}

	/** Recarrega o arquivo salvo (descarta alterações pendentes). */
	void recarregar() throws IOException {
		carregar();
	}

	/** Descarta alterações pendentes restaurando o último arquivo salvo. */
	void descartar() throws IOException {
		carregar();
	}

	/**
	 * Move a âncora principal da zona para as coordenadas de mundo informadas.
	 * Polígono de hit e slots de navio/NPC permanecem intactos.
	 */
	boolean moverAncoraZona(String id, double x, double y) {
		ZonaEditor zona = zona(id);
		if (zona == null) {
			ultimoErro = "Zona desconhecida: " + id;
			return false;
		}
		double[] alvo = aplicarSnap(x, y);
		try {
			Ponto2D novaAncora = new Ponto2D(alvo[0], alvo[1]);
			if (zonaAtual(zona.id()).ancora().equals(novaAncora)) {
				ultimoErro = "";
				return true;
			}
			List<ZonaIsometrica> zonasNovas = new ArrayList<>(layout.zonas().size());
			for (ZonaIsometrica atual : layout.zonas()) {
				if (atual.id().equals(zona.id())) {
					zonasNovas.add(new ZonaIsometrica(atual.id(), atual.poligono(), novaAncora,
							atual.ancorasNavio(), atual.ancorasNpc(), atual.ancoraMercador()));
				} else {
					zonasNovas.add(atual);
				}
			}
			return aplicar(zonasNovas, layout.portos(), Set.of(zona.id()), Set.of(),
					validado -> erroAncoraSobreBorda(validado, zona.id()));
		} catch (RuntimeException e) {
			ultimoErro = mensagemErro(e);
			return false;
		}
	}

	/** Alias compatível com o editor clássico para {@link #moverAncoraZona}. */
	boolean moverZona(String id, double x, double y) {
		return moverAncoraZona(id, x, y);
	}

	/**
	 * Move a âncora preferencial do mercador ({@code ancoraMercador}) da zona
	 * para as coordenadas de mundo informadas, validando pelo
	 * {@link LayoutIsometrico#deGeometria} dentro do polígono da zona e do mundo.
	 * Polígono, âncora principal e slots de navio/NPC permanecem intactos.
	 */
	boolean moverAncoraMercador(String zonaId, double x, double y) {
		ZonaEditor zona = zona(zonaId);
		if (zona == null) {
			ultimoErro = "Zona desconhecida: " + zonaId;
			return false;
		}
		double[] alvo = aplicarSnap(x, y);
		try {
			Ponto2D novaAncora = new Ponto2D(alvo[0], alvo[1]);
			if (zona.ancoraMercador().equals(novaAncora)
					&& zonaAtual(zona.id()).ancoraMercador() != null) {
				ultimoErro = "";
				return true;
			}
			List<ZonaIsometrica> zonasNovas = new ArrayList<>(layout.zonas().size());
			for (ZonaIsometrica atual : layout.zonas()) {
				if (atual.id().equals(zona.id())) {
					zonasNovas.add(new ZonaIsometrica(atual.id(), atual.poligono(), atual.ancora(),
							atual.ancorasNavio(), atual.ancorasNpc(), novaAncora));
				} else {
					zonasNovas.add(atual);
				}
			}
			return aplicar(zonasNovas, layout.portos(), Set.of(zona.id()), Set.of(), null);
		} catch (RuntimeException e) {
			ultimoErro = mensagemErro(e);
			return false;
		}
	}

	/**
	 * Move o porto informado (id do porto {@code Pxx} ou id da zona dona):
	 * translada a âncora e todos os vértices do polígono juntos, preservando
	 * forma, tamanho e {@code zonaId}.
	 */
	boolean moverPorto(String id, double x, double y) {
		if (id == null || id.isBlank()) {
			ultimoErro = "Porto não informado";
			return false;
		}
		Optional<PortoIsometrico> direto = layout.porto(id.trim().toUpperCase());
		String zonaId;
		String portoId;
		if (direto.isPresent()) {
			portoId = direto.get().id();
			zonaId = direto.get().zonaId();
		} else {
			ZonaEditor zona = zona(id);
			if (zona == null) {
				ultimoErro = "Porto ou zona desconhecida: " + id;
				return false;
			}
			if (!zona.possuiPorto()) {
				ultimoErro = "A zona " + zona.id() + " não possui porto";
				return false;
			}
			portoId = zona.portoId();
			zonaId = zona.id();
		}
		Optional<PortoIsometrico> atualOpt = layout.porto(portoId);
		if (atualOpt.isEmpty()) {
			ultimoErro = "Porto ausente no layout: " + portoId;
			return false;
		}
		double[] alvo = aplicarSnap(x, y);
		try {
			PortoIsometrico atual = atualOpt.get();
			Ponto2D novaAncora = new Ponto2D(alvo[0], alvo[1]);
			double dx = novaAncora.x() - atual.ancora().x();
			double dy = novaAncora.y() - atual.ancora().y();
			if (dx == 0.0 && dy == 0.0) {
				ultimoErro = "";
				return true;
			}
			List<Ponto2D> vertices = new ArrayList<>(atual.poligono().vertices().size());
			for (Ponto2D vertice : atual.poligono().vertices()) {
				vertices.add(new Ponto2D(vertice.x() + dx, vertice.y() + dy));
			}
			PortoIsometrico novoPorto = new PortoIsometrico(atual.id(), atual.zonaId(),
					new PoligonoIsometrico(vertices), novaAncora);
			List<PortoIsometrico> portosNovos = new ArrayList<>(layout.portos().size());
			for (PortoIsometrico porto : layout.portos()) {
				portosNovos.add(porto.id().equals(atual.id()) ? novoPorto : porto);
			}
			final String zonaPorto = zonaId;
			return aplicar(layout.zonas(), portosNovos, Set.of(), Set.of(zonaPorto),
					validado -> erroRetanguloPorto(validado, portoId));
		} catch (RuntimeException e) {
			ultimoErro = mensagemErro(e);
			return false;
		}
	}

	/** Move o handle de navio {@code indice} (0..2) da zona informada. */
	boolean moverAncoraNavio(String zonaId, int indice, double x, double y) {
		return moverAncoraSlot(zonaId, indice, x, y, true);
	}

	/** Move o handle de NPC {@code indice} (0..1) da zona informada. */
	boolean moverAncoraNpc(String zonaId, int indice, double x, double y) {
		return moverAncoraSlot(zonaId, indice, x, y, false);
	}

	private boolean moverAncoraSlot(String zonaId, int indice, double x, double y, boolean navio) {
		ZonaEditor zona = zona(zonaId);
		if (zona == null) {
			ultimoErro = "Zona desconhecida: " + zonaId;
			return false;
		}
		ZonaIsometrica atual = zonaAtual(zona.id());
		List<Ponto2D> listaAtual = navio ? atual.ancorasNavio() : atual.ancorasNpc();
		if (indice < 0 || indice >= listaAtual.size()) {
			ultimoErro = "Índice de " + (navio ? "navio" : "NPC") + " inválido na zona " + zona.id()
					+ ": " + indice;
			return false;
		}
		double[] alvo = aplicarSnap(x, y);
		try {
			Ponto2D novaAncora = new Ponto2D(alvo[0], alvo[1]);
			if (listaAtual.get(indice).equals(novaAncora)) {
				ultimoErro = "";
				return true;
			}
			List<Ponto2D> novaLista = new ArrayList<>(listaAtual);
			novaLista.set(indice, novaAncora);
			List<ZonaIsometrica> zonasNovas = new ArrayList<>(layout.zonas().size());
			for (ZonaIsometrica z : layout.zonas()) {
				if (z.id().equals(zona.id())) {
					zonasNovas.add(navio
							? new ZonaIsometrica(z.id(), z.poligono(), z.ancora(), novaLista, z.ancorasNpc(),
									z.ancoraMercador())
							: new ZonaIsometrica(z.id(), z.poligono(), z.ancora(), z.ancorasNavio(), novaLista,
									z.ancoraMercador()));
				} else {
					zonasNovas.add(z);
				}
			}
			return aplicar(zonasNovas, layout.portos(), Set.of(zona.id()), Set.of(), null);
		} catch (RuntimeException e) {
			ultimoErro = mensagemErro(e);
			return false;
		}
	}

	private ZonaIsometrica zonaAtual(String id) {
		return layout.zona(id)
				.orElseThrow(() -> new IllegalStateException("Zona ausente no layout atual: " + id));
	}

	private double[] aplicarSnap(double x, double y) {
		if (!snapAtivo) {
			return new double[] { x, y };
		}
		return new double[] { Math.round(x / GRADE_MUNDO) * GRADE_MUNDO,
				Math.round(y / GRADE_MUNDO) * GRADE_MUNDO };
	}

	private boolean aplicar(List<ZonaIsometrica> zonasNovas, List<PortoIsometrico> portosNovos,
			Set<String> zonasMovidas, Set<String> portosMovidos, Function<LayoutIsometrico, String> restricao) {
		try {
			LayoutIsometrico validado = LayoutIsometrico.deGeometria(layout.versao(), layout.mundoLargura(),
					layout.mundoAltura(), layout.origem(), layout.proporcao(), layout.unidade(), zonasNovas,
					portosNovos, mapa);
			if (restricao != null) {
				String motivo = restricao.apply(validado);
				if (motivo != null && !motivo.isBlank()) {
					ultimoErro = motivo;
					return false;
				}
			}
			layout = validado;
			zonasAlteradas.addAll(zonasMovidas);
			portosAlterados.addAll(portosMovidos);
			alterado = true;
			ultimoErro = "";
			return true;
		} catch (RuntimeException e) {
			ultimoErro = mensagemErro(e);
			return false;
		}
	}

	private static String erroAncoraSobreBorda(LayoutIsometrico validado, String zonaId) {
		ZonaIsometrica zona = validado.zona(zonaId).orElseThrow();
		if (estaSobreBorda(zona.poligono(), zona.ancora())) {
			return "A âncora da zona " + zonaId
					+ " não pode ficar exatamente sobre a fronteira do polígono";
		}
		return null;
	}

	private static boolean estaSobreBorda(PoligonoIsometrico poligono, Ponto2D ponto) {
		List<Ponto2D> vertices = poligono.vertices();
		for (int i = 0, j = vertices.size() - 1; i < vertices.size(); j = i++) {
			Ponto2D a = vertices.get(j);
			Ponto2D b = vertices.get(i);
			double dx = b.x() - a.x();
			double dy = b.y() - a.y();
			double comprimento = Math.hypot(dx, dy);
			if (comprimento <= EPS_BORDA) {
				if (ponto.distancia(a) <= EPS_BORDA) {
					return true;
				}
				continue;
			}
			double distancia = Math.abs((ponto.x() - a.x()) * dy - (ponto.y() - a.y()) * dx) / comprimento;
			if (distancia <= EPS_BORDA) {
				double projecao = ((ponto.x() - a.x()) * dx + (ponto.y() - a.y()) * dy)
						/ (comprimento * comprimento);
				if (projecao >= -EPS_BORDA && projecao <= 1.0 + EPS_BORDA) {
					return true;
				}
			}
		}
		return false;
	}

	private static String erroRetanguloPorto(LayoutIsometrico validado, String portoId) {
		PortoIsometrico porto = validado.porto(portoId).orElseThrow();
		ZonaIsometrica zona = validado.zona(porto.zonaId()).orElseThrow();
		double pivoX = LayoutIsometrico.PORTO_LARGURA_MUNDO / 2.0;
		double pivoY = Math.max(0.0,
				LayoutIsometrico.PORTO_ALTURA_MUNDO - LayoutIsometrico.PORTO_MARGEM_BASE_MUNDO);
		double minX = porto.ancora().x() - pivoX;
		double maxX = minX + LayoutIsometrico.PORTO_LARGURA_MUNDO;
		double minY = porto.ancora().y() - pivoY;
		double maxY = minY + LayoutIsometrico.PORTO_ALTURA_MUNDO;
		if (minX < 0 || minY < 0 || maxX > validado.mundoLargura() || maxY > validado.mundoAltura()) {
			return "O porto " + portoId + " (sprite " + (int) LayoutIsometrico.PORTO_LARGURA_MUNDO + "×"
					+ (int) LayoutIsometrico.PORTO_ALTURA_MUNDO + ") sairia do mundo em x="
					+ formatar(porto.ancora().x()) + ", y=" + formatar(porto.ancora().y());
		}
		Ponto2D[] cantos = {
				new Ponto2D(minX, minY), new Ponto2D(maxX, minY),
				new Ponto2D(maxX, maxY), new Ponto2D(minX, maxY) };
		for (Ponto2D canto : cantos) {
			if (!zona.poligono().contem(canto)) {
				return "O porto " + portoId + " (sprite " + (int) LayoutIsometrico.PORTO_LARGURA_MUNDO + "×"
						+ (int) LayoutIsometrico.PORTO_ALTURA_MUNDO + " com pivô base) sairia da zona "
						+ zona.id() + " em x=" + formatar(porto.ancora().x()) + ", y="
						+ formatar(porto.ancora().y());
			}
		}
		return null;
	}

	private List<ZonaEditor> criarEditores() {
		List<ZonaEditor> lista = new ArrayList<>(layout.zonas().size());
		for (ZonaIsometrica zona : layout.zonas()) {
			lista.add(new ZonaEditor(zona.id()));
		}
		return List.copyOf(lista);
	}

	String gerarConteudo() {
		return layout.paraJson();
	}

	/**
	 * Revalida o conteúdo pelo parser do módulo, preserva o arquivo anterior em
	 * {@code <arquivo>.bak} (sobrescrevendo backup anterior), grava a versão
	 * canônica atomicamente e copia em melhor esforço para {@code target/classes}
	 * do módulo isométrico quando esse diretório existir.
	 *
	 * @throws IOException se a validação ou a gravação falhar
	 */
	void salvar() throws IOException {
		String conteudo = gerarConteudo();
		LayoutIsometrico validado;
		try {
			validado = LayoutIsometrico.deJson(conteudo, mapa);
		} catch (RuntimeException e) {
			throw new IOException("Layout isométrico inválido ao salvar: " + e.getMessage(), e);
		}
		Path pasta = arquivo.getParent();
		if (pasta != null) {
			Files.createDirectories(pasta);
		}
		if (Files.isRegularFile(arquivo)) {
			Path backup = arquivo.resolveSibling(arquivo.getFileName().toString() + SUFIXO_BACKUP);
			Files.copy(arquivo, backup, StandardCopyOption.REPLACE_EXISTING);
		}
		Path temporario = arquivo.resolveSibling(arquivo.getFileName().toString() + "."
				+ Long.toHexString(System.nanoTime()) + ".tmp");
		String textoFinal = validado.paraJson();
		try {
			Files.writeString(temporario, textoFinal, StandardCharsets.UTF_8);
			try {
				Files.move(temporario, arquivo, StandardCopyOption.ATOMIC_MOVE,
						StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temporario);
		}
		layout = validado;
		zonasAlteradas.clear();
		portosAlterados.clear();
		alterado = false;
		ultimoErro = "";
		copiarParaTargetClasses(textoFinal);
	}

	private void copiarParaTargetClasses(String conteudo) {
		Optional<Path> destino = destinoTargetClasses();
		if (destino.isEmpty()) {
			return;
		}
		try {
			Files.writeString(destino.get(), conteudo, StandardCharsets.UTF_8);
		} catch (IOException e) {
			// Conveniência de desenvolvimento best-effort; o arquivo-fonte já foi salvo.
		}
	}

	/**
	 * Só devolve destino para o JSON FONTE canônico do módulo
	 * ({@code .../mermar-apresentacao-isometrica/src/main/resources/mermar/isometrico/mapa-isometrico.json}).
	 * Cópias temporárias/outros caminhos nunca tocam {@code target/classes}.
	 */
	private Optional<Path> destinoTargetClasses() {
		int sufixo = CAMINHO_RELATIVO.getNameCount();
		if (arquivo.getNameCount() <= sufixo || !arquivo.endsWith(CAMINHO_RELATIVO)) {
			return Optional.empty();
		}
		Path raizProjeto = arquivo.getParent();
		for (int i = 0; i < sufixo - 1 && raizProjeto != null; i++) {
			raizProjeto = raizProjeto.getParent();
		}
		if (raizProjeto == null) {
			return Optional.empty();
		}
		Path pasta = raizProjeto.resolve(Path.of("mermar-apresentacao-isometrica", "target", "classes", "mermar",
				"isometrico"));
		if (!Files.isDirectory(pasta)) {
			return Optional.empty();
		}
		return Optional.of(pasta.resolve(arquivo.getFileName().toString()));
	}

	static Path resolverArquivoPadrao() {
		String propriedade = System.getProperty(PROPRIEDADE_ARQUIVO);
		if (propriedade != null && !propriedade.isBlank()) {
			return Path.of(propriedade).toAbsolutePath().normalize();
		}
		Path encontrado = procurarLayout(Path.of("").toAbsolutePath());
		if (encontrado != null) {
			return encontrado;
		}
		try {
			URL local = MapaIsometricoEditor.class.getProtectionDomain().getCodeSource().getLocation();
			if (local != null) {
				encontrado = procurarLayout(Path.of(local.toURI()));
				if (encontrado != null) {
					return encontrado;
				}
			}
		} catch (URISyntaxException | RuntimeException e) {
			// Sem code source local (por exemplo, execução a partir de JAR).
		}
		return CAMINHO_RELATIVO.toAbsolutePath().normalize();
	}

	private static Path procurarLayout(Path inicio) {
		Path atual = inicio;
		for (int nivel = 0; nivel < 8 && atual != null; nivel++, atual = atual.getParent()) {
			Path direto = atual.resolve(CAMINHO_RELATIVO);
			if (Files.isRegularFile(direto)) {
				return direto.normalize();
			}
		}
		return null;
	}

	private static String formatar(double valor) {
		if (valor == Math.rint(valor) && Math.abs(valor) < 1e15) {
			return Long.toString((long) valor);
		}
		return java.math.BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
	}

	private static String mensagemErro(RuntimeException e) {
		String mensagem = e.getMessage();
		return mensagem == null || mensagem.isBlank() ? e.getClass().getSimpleName() : mensagem;
	}
}
