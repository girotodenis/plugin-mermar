package com.dsg.nexusmod.mermar.dominio.comando;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.valor.CapitaoId;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.EventoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

/**
 * Comando de domínio já discriminado pelo comando ou subação.
 *
 * <p>O documento original é mantido em cada variante para preservar campos
 * opcionais, extensões e a representação exata aceita pela API atual. Os
 * acessores tipados de ID/valor convertem para {@code dominio.valor} apenas
 * quando o campo existe e é válido; ausência, branco ou número inválido
 * continuam resultando em {@link Optional#empty()}, sem endurecer a validação
 * do agregado. Os acessores {@code *Texto}/{@code *Numero} preservam o texto
 * ou número bruto do documento como adaptadores de borda.</p>
 */
public sealed interface ComandoJogo permits
		ComandoJogo.EscolherNavio,
		ComandoJogo.EscolherCapitaoDraft,
		ComandoJogo.EscolherSucessor,
		ComandoJogo.EscolherEvento,
		ComandoJogo.AdicionarCartaTeste,
		ComandoJogo.AdicionarRecursoTeste,
		ComandoJogo.ConfirmarResumo,
		ComandoJogo.ConfirmarFeedback,
		ComandoJogo.ConfirmarRelatorioBatalha,
		ComandoJogo.ResolverDecisao,
		ComandoJogo.Mover,
		ComandoJogo.Rastrear,
		ComandoJogo.Passar,
		ComandoJogo.UsarCartaGloria,
		ComandoJogo.Aposentar,
		ComandoJogo.DeclararVitoria,
		ComandoJogo.AplicarSaque,
		ComandoJogo.PagarPerdao,
		ComandoJogo.AbrirAcaoPorto,
		ComandoJogo.Vender,
		ComandoJogo.ConsultarOfertaCompra,
		ComandoJogo.Comprar,
		ComandoJogo.ComprarNavio,
		ComandoJogo.Reparar,
		ComandoJogo.ReparoCompleto,
		ComandoJogo.ComprarModificacao,
		ComandoJogo.ReativarCasco,
		ComandoJogo.ArmaEspecial,
		ComandoJogo.RecrutarTestar,
		ComandoJogo.RecrutarConfirmar,
		ComandoJogo.RecrutarCancelar,
		ComandoJogo.ObterRumor,
		ComandoJogo.InvestigarRumorNoPorto,
		ComandoJogo.InvestigarRumorDireto,
		ComandoJogo.ReivindicarMissao,
		ComandoJogo.ProgressoMissao,
		ComandoJogo.ConcluirMissao,
		ComandoJogo.ContratarEspecialista,
		ComandoJogo.EnterrarOuro,
		ComandoJogo.EnterrarOuroDireto,
		ComandoJogo.AcaoPortoDesconhecida,
		ComandoJogo.Desconhecida {

	/**
	 * Documento JSON original do comando (cópia destacada e imutável), preservando
	 * campos opcionais, aliases e extensões aceitas pela borda.
	 *
	 * @return documento JSON imutável do comando
	 */
	ObjetoJson documento();

	/**
	 * Indica se o campo existe no documento, mesmo com valor nulo JSON.
	 *
	 * @param campo nome do campo
	 * @return {@code true} quando presente
	 */
	default boolean contem(String campo) {
		return documento().contains(campo);
	}

	/**
	 * Lê o campo como texto bruto, sem validação de conteúdo.
	 *
	 * @param campo nome do campo
	 * @return texto do campo, ou vazio se ausente/não textual
	 */
	default Optional<String> texto(String campo) {
		return documento().getString(campo);
	}

	/**
	 * Lê o campo como número bruto (BigDecimal), usado por adaptadores de borda.
	 *
	 * @param campo nome do campo
	 * @return número do campo, ou vazio se ausente/não numérico
	 */
	default Optional<BigDecimal> numero(String campo) {
		return documento().getNumber(campo);
	}

	/**
	 * Lê o campo como booleano bruto.
	 *
	 * @param campo nome do campo
	 * @return booleano do campo, ou vazio se ausente/não booleano
	 */
	default Optional<Boolean> booleano(String campo) {
		return documento().getBoolean(campo);
	}

	/**
	 * Lê o campo como lista JSON bruta.
	 *
	 * @param campo nome do campo
	 * @return lista JSON do campo, ou vazio se ausente/não é lista
	 */
	default Optional<ListaJson> lista(String campo) {
		return documento().getArray(campo);
	}

	// Cópia defensiva no construtor de cada variante: o comando não compartilha o
	// documento mutável da borda nem depende de referência externa.
	private static ObjetoJson copiar(ObjetoJson documento) {
		return Objects.requireNonNull(documento, "documento do comando é obrigatório").copia();
	}

	/** Escolha de navio no início da partida; campos {@code navio} e, opcional, {@code capitao}. */
	record EscolherNavio(ObjetoJson documento) implements ComandoJogo {
		public EscolherNavio { documento = copiar(documento); }

		/** Identificador textual do navio escolhido. */
		public Optional<String> navio() { return texto("navio"); }

		/** Capitão escolhido como ID tipado; vazio se ausente ou inválido. */
		public Optional<CapitaoId> capitao() {
			return CamposComando.id(documento, "capitao").map(CapitaoId::de);
		}

		/** Texto bruto do campo {@code capitao}. */
		public Optional<String> capitaoTexto() { return texto("capitao"); }
	}

	/** Escolha de carta da mão no draft de capitães (campo {@code capitao}). */
	record EscolherCapitaoDraft(ObjetoJson documento) implements ComandoJogo {
		public EscolherCapitaoDraft { documento = copiar(documento); }

		/** Capitão escolhido como ID tipado. */
		public Optional<CapitaoId> capitao() {
			return CamposComando.id(documento, "capitao").map(CapitaoId::de);
		}

		/** Texto bruto do campo {@code capitao}. */
		public Optional<String> capitaoTexto() { return texto("capitao"); }
	}

	/** Escolha do capitão sucessor no lote de sucessão (campo {@code capitao}). */
	record EscolherSucessor(ObjetoJson documento) implements ComandoJogo {
		public EscolherSucessor { documento = copiar(documento); }

		/** Capitão sucessor como ID tipado. */
		public Optional<CapitaoId> capitao() {
			return CamposComando.id(documento, "capitao").map(CapitaoId::de);
		}

		/** Texto bruto do campo {@code capitao}. */
		public Optional<String> capitaoTexto() { return texto("capitao"); }
	}

	/** Escolha manual do evento da rodada no modo teste (campo {@code evento}). */
	record EscolherEvento(ObjetoJson documento) implements ComandoJogo {
		public EscolherEvento { documento = copiar(documento); }

		/** Evento escolhido como ID tipado. */
		public Optional<EventoId> evento() {
			return CamposComando.id(documento, "evento").map(EventoId::de);
		}

		/** Texto bruto do campo {@code evento}. */
		public Optional<String> eventoTexto() { return texto("evento"); }
	}

	/** Adição de carta ao inventário no modo teste; campos {@code jogador} e {@code carta}. */
	record AdicionarCartaTeste(ObjetoJson documento) implements ComandoJogo {
		public AdicionarCartaTeste { documento = copiar(documento); }

		/** Jogador alvo como ID tipado; ausente significa o próprio autor na borda. */
		public Optional<JogadorId> jogador() {
			return CamposComando.id(documento, "jogador").map(JogadorId::de);
		}

		/** Carta escolhida como ID tipado. */
		public Optional<CartaId> carta() {
			return CamposComando.id(documento, "carta").map(CartaId::de);
		}
	}

	/** Adição de recurso ao inventário no modo teste; campos {@code jogador} e {@code carta}. */
	record AdicionarRecursoTeste(ObjetoJson documento) implements ComandoJogo {
		public AdicionarRecursoTeste { documento = copiar(documento); }

		/** Jogador dono do recurso como ID tipado. */
		public Optional<JogadorId> jogador() {
			return CamposComando.id(documento, "jogador").map(JogadorId::de);
		}

		/** Carta de carga escolhida como ID tipado (quando aplicável). */
		public Optional<CartaId> carta() {
			return CamposComando.id(documento, "carta").map(CartaId::de);
		}
	}

	/** Confirmação do resumo inicial da partida; não possui campos próprios além do documento. */
	record ConfirmarResumo(ObjetoJson documento) implements ComandoJogo {
		public ConfirmarResumo { documento = copiar(documento); }
	}

	/** Confirmação do feedback de evento (rolagem/dano); campo opcional {@code feedbackId}. */
	record ConfirmarFeedback(ObjetoJson documento) implements ComandoJogo {
		public ConfirmarFeedback { documento = copiar(documento); }

		/** Identificador do feedback confirmado. */
		public Optional<String> feedbackId() { return texto("feedbackId"); }
	}

	/** Confirmação do relatório final de combate mercante ou naval. */
	record ConfirmarRelatorioBatalha(ObjetoJson documento) implements ComandoJogo {
		public ConfirmarRelatorioBatalha { documento = copiar(documento); }
	}

	/**
	 * Resolução de decisão pendente; campos {@code decisaoId}, {@code opcao} e
	 * {@code dados} (lista JSON opcional enviada por decisões específicas).
	 */
	record ResolverDecisao(ObjetoJson documento) implements ComandoJogo {
		public ResolverDecisao { documento = copiar(documento); }

		/** Decisão pendente como ID tipado. */
		public Optional<DecisaoId> decisaoId() {
			return CamposComando.id(documento, "decisaoId").map(DecisaoId::de);
		}

		/** Texto bruto do campo {@code decisaoId}. */
		public Optional<String> decisaoIdTexto() { return texto("decisaoId"); }

		/** Opção escolhida pelo jogador. */
		public Optional<String> opcao() { return texto("opcao"); }

		/** Lista JSON de dados adicionais da decisão. */
		public Optional<ListaJson> dados() { return lista("dados"); }
	}

	/** Movimento do navio: campo {@code zona} (obrigatório no agregado) e {@code porto} opcional. */
	record Mover(ObjetoJson documento) implements ComandoJogo {
		public Mover { documento = copiar(documento); }

		/** Zona de destino como ID tipado. */
		public Optional<ZonaId> zona() {
			return CamposComando.id(documento, "zona").map(ZonaId::de);
		}

		/** Porto de destino como ID tipado, quando a parada ocorre em porto. */
		public Optional<PortoId> porto() {
			return CamposComando.id(documento, "porto").map(PortoId::de);
		}

		/** Texto bruto do campo {@code zona}. */
		public Optional<String> zonaTexto() { return texto("zona"); }

		/** Texto bruto do campo {@code porto}. */
		public Optional<String> portoTexto() { return texto("porto"); }
	}

	/** Ação de rastrear piratas/navios na zona corrente. */
	record Rastrear(ObjetoJson documento) implements ComandoJogo {
		public Rastrear { documento = copiar(documento); }
	}

	/** Passa a vez sem executar ação de turno. */
	record Passar(ObjetoJson documento) implements ComandoJogo {
		public Passar { documento = copiar(documento); }
	}

	/** Uso de carta de glória do inventário (campo {@code carta}). */
	record UsarCartaGloria(ObjetoJson documento) implements ComandoJogo {
		public UsarCartaGloria { documento = copiar(documento); }

		/** Carta de glória usada como ID tipado. */
		public Optional<CartaId> carta() {
			return CamposComando.id(documento, "carta").map(CartaId::de);
		}
	}

	/** Aposentadoria do capitão. */
	record Aposentar(ObjetoJson documento) implements ComandoJogo {
		public Aposentar { documento = copiar(documento); }
	}

	/** Declaração de vitória do jogador. */
	record DeclararVitoria(ObjetoJson documento) implements ComandoJogo {
		public DeclararVitoria { documento = copiar(documento); }
	}

	/**
	 * Aplicação de saque após vitória: modo de escolha e recursos retirados
	 * (ouro, cargas, cartas, rumor, armas, especialistas) e opção de capturar o
	 * navio.
	 */
	record AplicarSaque(ObjetoJson documento) implements ComandoJogo {
		public AplicarSaque { documento = copiar(documento); }

		/** Modo do saque. */
		public Optional<String> modo() { return texto("modo"); }

		/** Ouro do saque como valor tipado; vazio se inválido. */
		public Optional<Ouro> ouro() { return CamposComando.ouro(numero("ouro")); }

		/** Número bruto do campo {@code ouro}. */
		public Optional<BigDecimal> ouroNumero() { return numero("ouro"); }

		/** Lista JSON de cargas saqueadas. */
		public Optional<ListaJson> cargas() { return lista("cargas"); }

		/** Lista JSON de cartas saqueadas. */
		public Optional<ListaJson> cartas() { return lista("cartas"); }

		/** Indica se o rumor do alvo foi saqueado. */
		public Optional<Boolean> rumor() { return booleano("rumor"); }

		/** Lista JSON de armas saqueadas. */
		public Optional<ListaJson> armas() { return lista("armas"); }

		/** Lista JSON de especialistas saqueados. */
		public Optional<ListaJson> especialistas() { return lista("especialistas"); }

		/** Indica se o navio do alvo será capturado. */
		public Optional<Boolean> capturarNavio() { return booleano("capturarNavio"); }
	}

	/** Pagamento de perdão associado a um evento (campo {@code evento}). */
	record PagarPerdao(ObjetoJson documento) implements ComandoJogo {
		public PagarPerdao { documento = copiar(documento); }

		/** Evento perdoado como ID tipado. */
		public Optional<EventoId> evento() {
			return CamposComando.id(documento, "evento").map(EventoId::de);
		}
	}

	/** Abre o contexto de ação dentro de um porto. */
	record AbrirAcaoPorto(ObjetoJson documento) implements ComandoJogo {
		public AbrirAcaoPorto { documento = copiar(documento); }
	}

	/** Venda de cargas no porto corrente. */
	record Vender(ObjetoJson documento) implements ComandoJogo {
		public Vender { documento = copiar(documento); }
	}

	/** Consulta a oferta de compra disponível no porto corrente. */
	record ConsultarOfertaCompra(ObjetoJson documento) implements ComandoJogo {
		public ConsultarOfertaCompra { documento = copiar(documento); }
	}

	/** Compra de mercadoria no porto corrente. */
	record Comprar(ObjetoJson documento) implements ComandoJogo {
		public Comprar { documento = copiar(documento); }
	}

	/** Compra de navio no estaleiro/porto. */
	record ComprarNavio(ObjetoJson documento) implements ComandoJogo {
		public ComprarNavio { documento = copiar(documento); }
	}

	/** Reparo parcial do casco/impactos no porto. */
	record Reparar(ObjetoJson documento) implements ComandoJogo {
		public Reparar { documento = copiar(documento); }
	}

	/** Reparo completo do navio no porto. */
	record ReparoCompleto(ObjetoJson documento) implements ComandoJogo {
		public ReparoCompleto { documento = copiar(documento); }
	}

	/** Compra de modificação de navio no porto. */
	record ComprarModificacao(ObjetoJson documento) implements ComandoJogo {
		public ComprarModificacao { documento = copiar(documento); }
	}

	/** Reativação do casco reforçado (modificação inativa) no porto. */
	record ReativarCasco(ObjetoJson documento) implements ComandoJogo {
		public ReativarCasco { documento = copiar(documento); }
	}

	/** Uso de arma especial do navio. */
	record ArmaEspecial(ObjetoJson documento) implements ComandoJogo {
		public ArmaEspecial { documento = copiar(documento); }
	}

	/** Executa o teste de recrutamento de tripulantes. */
	record RecrutarTestar(ObjetoJson documento) implements ComandoJogo {
		public RecrutarTestar { documento = copiar(documento); }
	}

	/** Confirma o recrutamento após o teste. */
	record RecrutarConfirmar(ObjetoJson documento) implements ComandoJogo {
		public RecrutarConfirmar { documento = copiar(documento); }
	}

	/** Cancela o recrutamento pendente. */
	record RecrutarCancelar(ObjetoJson documento) implements ComandoJogo {
		public RecrutarCancelar { documento = copiar(documento); }
	}

	/** Obtém um rumor no porto/zona conforme as regras de revelação. */
	record ObterRumor(ObjetoJson documento) implements ComandoJogo {
		public ObterRumor { documento = copiar(documento); }
	}

	/** Investiga rumor diretamente no porto. */
	record InvestigarRumorNoPorto(ObjetoJson documento) implements ComandoJogo {
		public InvestigarRumorNoPorto { documento = copiar(documento); }
	}

	/** Investiga rumor por caminho direto (sem etapa de porto). */
	record InvestigarRumorDireto(ObjetoJson documento) implements ComandoJogo {
		public InvestigarRumorDireto { documento = copiar(documento); }
	}

	/** Reivindica uma missão disponível no tabuleiro. */
	record ReivindicarMissao(ObjetoJson documento) implements ComandoJogo {
		public ReivindicarMissao { documento = copiar(documento); }
	}

	/** Registra progresso da missão ativa do jogador. */
	record ProgressoMissao(ObjetoJson documento) implements ComandoJogo {
		public ProgressoMissao { documento = copiar(documento); }
	}

	/** Conclui a missão ativa do jogador. */
	record ConcluirMissao(ObjetoJson documento) implements ComandoJogo {
		public ConcluirMissao { documento = copiar(documento); }
	}

	/** Contratação de especialista (campo {@code carta} de tipo especialista). */
	record ContratarEspecialista(ObjetoJson documento) implements ComandoJogo {
		public ContratarEspecialista { documento = copiar(documento); }

		/** Carta de especialista como ID tipado. */
		public Optional<CartaId> carta() {
			return CamposComando.id(documento, "carta").map(CartaId::de);
		}
	}

	/** Entierro de ouro (com contexto de porto/ação). */
	record EnterrarOuro(ObjetoJson documento) implements ComandoJogo {
		public EnterrarOuro { documento = copiar(documento); }

		/** Quantidade de ouro como valor tipado; vazio se ausente/inválida. */
		public Optional<Ouro> quantidade() { return CamposComando.ouro(numero("quantidade")); }

		/** Número bruto do campo {@code quantidade}. */
		public Optional<BigDecimal> quantidadeNumero() { return numero("quantidade"); }
	}

	/** Variante direta de enterrar ouro, sem etapa intermediária de porto. */
	record EnterrarOuroDireto(ObjetoJson documento) implements ComandoJogo {
		public EnterrarOuroDireto { documento = copiar(documento); }

		/** Quantidade de ouro como valor tipado; vazio se ausente/inválida. */
		public Optional<Ouro> quantidade() { return CamposComando.ouro(numero("quantidade")); }

		/** Número bruto do campo {@code quantidade}. */
		public Optional<BigDecimal> quantidadeNumero() { return numero("quantidade"); }
	}

	/**
	 * Ação de porto não reconhecida pelo domínio; preserva o documento para que
	 * a borda reporte o erro com o nome da ação original.
	 */
	record AcaoPortoDesconhecida(ObjetoJson documento) implements ComandoJogo {
		public AcaoPortoDesconhecida { documento = copiar(documento); }
	}

	/** Comando não reconhecido; mantém o documento original e é rejeitado pelo agregado. */
	record Desconhecida(ObjetoJson documento) implements ComandoJogo {
		public Desconhecida { documento = copiar(documento); }
	}
}
