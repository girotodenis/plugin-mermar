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

	ObjetoJson documento();

	default boolean contem(String campo) {
		return documento().contains(campo);
	}

	default Optional<String> texto(String campo) {
		return documento().getString(campo);
	}

	default Optional<BigDecimal> numero(String campo) {
		return documento().getNumber(campo);
	}

	default Optional<Boolean> booleano(String campo) {
		return documento().getBoolean(campo);
	}

	default Optional<ListaJson> lista(String campo) {
		return documento().getArray(campo);
	}

	private static ObjetoJson copiar(ObjetoJson documento) {
		return Objects.requireNonNull(documento, "documento do comando é obrigatório").copia();
	}

	record EscolherNavio(ObjetoJson documento) implements ComandoJogo {
		public EscolherNavio { documento = copiar(documento); }
		public Optional<String> navio() { return texto("navio"); }
		public Optional<CapitaoId> capitao() {
			return CamposComando.id(documento, "capitao").map(CapitaoId::de);
		}
		public Optional<String> capitaoTexto() { return texto("capitao"); }
	}

	record EscolherCapitaoDraft(ObjetoJson documento) implements ComandoJogo {
		public EscolherCapitaoDraft { documento = copiar(documento); }
		public Optional<CapitaoId> capitao() {
			return CamposComando.id(documento, "capitao").map(CapitaoId::de);
		}
		public Optional<String> capitaoTexto() { return texto("capitao"); }
	}

	record EscolherSucessor(ObjetoJson documento) implements ComandoJogo {
		public EscolherSucessor { documento = copiar(documento); }
		public Optional<CapitaoId> capitao() {
			return CamposComando.id(documento, "capitao").map(CapitaoId::de);
		}
		public Optional<String> capitaoTexto() { return texto("capitao"); }
	}

	record EscolherEvento(ObjetoJson documento) implements ComandoJogo {
		public EscolherEvento { documento = copiar(documento); }
		public Optional<EventoId> evento() {
			return CamposComando.id(documento, "evento").map(EventoId::de);
		}
		public Optional<String> eventoTexto() { return texto("evento"); }
	}

	record AdicionarCartaTeste(ObjetoJson documento) implements ComandoJogo {
		public AdicionarCartaTeste { documento = copiar(documento); }
		public Optional<JogadorId> jogador() {
			return CamposComando.id(documento, "jogador").map(JogadorId::de);
		}
		public Optional<CartaId> carta() {
			return CamposComando.id(documento, "carta").map(CartaId::de);
		}
	}

	record AdicionarRecursoTeste(ObjetoJson documento) implements ComandoJogo {
		public AdicionarRecursoTeste { documento = copiar(documento); }
		public Optional<JogadorId> jogador() {
			return CamposComando.id(documento, "jogador").map(JogadorId::de);
		}
		public Optional<CartaId> carta() {
			return CamposComando.id(documento, "carta").map(CartaId::de);
		}
	}

	record ConfirmarResumo(ObjetoJson documento) implements ComandoJogo {
		public ConfirmarResumo { documento = copiar(documento); }
	}

	record ResolverDecisao(ObjetoJson documento) implements ComandoJogo {
		public ResolverDecisao { documento = copiar(documento); }
		public Optional<DecisaoId> decisaoId() {
			return CamposComando.id(documento, "decisaoId").map(DecisaoId::de);
		}
		public Optional<String> decisaoIdTexto() { return texto("decisaoId"); }
		public Optional<String> opcao() { return texto("opcao"); }
		public Optional<ListaJson> dados() { return lista("dados"); }
	}

	record Mover(ObjetoJson documento) implements ComandoJogo {
		public Mover { documento = copiar(documento); }
		public Optional<ZonaId> zona() {
			return CamposComando.id(documento, "zona").map(ZonaId::de);
		}
		public Optional<PortoId> porto() {
			return CamposComando.id(documento, "porto").map(PortoId::de);
		}
		public Optional<String> zonaTexto() { return texto("zona"); }
		public Optional<String> portoTexto() { return texto("porto"); }
	}

	record Rastrear(ObjetoJson documento) implements ComandoJogo {
		public Rastrear { documento = copiar(documento); }
	}

	record Passar(ObjetoJson documento) implements ComandoJogo {
		public Passar { documento = copiar(documento); }
	}

	record UsarCartaGloria(ObjetoJson documento) implements ComandoJogo {
		public UsarCartaGloria { documento = copiar(documento); }
		public Optional<CartaId> carta() {
			return CamposComando.id(documento, "carta").map(CartaId::de);
		}
	}

	record Aposentar(ObjetoJson documento) implements ComandoJogo {
		public Aposentar { documento = copiar(documento); }
	}

	record DeclararVitoria(ObjetoJson documento) implements ComandoJogo {
		public DeclararVitoria { documento = copiar(documento); }
	}

	record AplicarSaque(ObjetoJson documento) implements ComandoJogo {
		public AplicarSaque { documento = copiar(documento); }
		public Optional<String> modo() { return texto("modo"); }
		public Optional<Ouro> ouro() { return CamposComando.ouro(numero("ouro")); }
		public Optional<BigDecimal> ouroNumero() { return numero("ouro"); }
		public Optional<ListaJson> cargas() { return lista("cargas"); }
		public Optional<ListaJson> cartas() { return lista("cartas"); }
		public Optional<Boolean> rumor() { return booleano("rumor"); }
		public Optional<ListaJson> armas() { return lista("armas"); }
		public Optional<ListaJson> especialistas() { return lista("especialistas"); }
		public Optional<Boolean> capturarNavio() { return booleano("capturarNavio"); }
	}

	record PagarPerdao(ObjetoJson documento) implements ComandoJogo {
		public PagarPerdao { documento = copiar(documento); }
		public Optional<EventoId> evento() {
			return CamposComando.id(documento, "evento").map(EventoId::de);
		}
	}

	record AbrirAcaoPorto(ObjetoJson documento) implements ComandoJogo {
		public AbrirAcaoPorto { documento = copiar(documento); }
	}

	record Vender(ObjetoJson documento) implements ComandoJogo {
		public Vender { documento = copiar(documento); }
	}

	record ConsultarOfertaCompra(ObjetoJson documento) implements ComandoJogo {
		public ConsultarOfertaCompra { documento = copiar(documento); }
	}

	record Comprar(ObjetoJson documento) implements ComandoJogo {
		public Comprar { documento = copiar(documento); }
	}

	record ComprarNavio(ObjetoJson documento) implements ComandoJogo {
		public ComprarNavio { documento = copiar(documento); }
	}

	record Reparar(ObjetoJson documento) implements ComandoJogo {
		public Reparar { documento = copiar(documento); }
	}

	record ReparoCompleto(ObjetoJson documento) implements ComandoJogo {
		public ReparoCompleto { documento = copiar(documento); }
	}

	record ComprarModificacao(ObjetoJson documento) implements ComandoJogo {
		public ComprarModificacao { documento = copiar(documento); }
	}

	record ReativarCasco(ObjetoJson documento) implements ComandoJogo {
		public ReativarCasco { documento = copiar(documento); }
	}

	record ArmaEspecial(ObjetoJson documento) implements ComandoJogo {
		public ArmaEspecial { documento = copiar(documento); }
	}

	record RecrutarTestar(ObjetoJson documento) implements ComandoJogo {
		public RecrutarTestar { documento = copiar(documento); }
	}

	record RecrutarConfirmar(ObjetoJson documento) implements ComandoJogo {
		public RecrutarConfirmar { documento = copiar(documento); }
	}

	record RecrutarCancelar(ObjetoJson documento) implements ComandoJogo {
		public RecrutarCancelar { documento = copiar(documento); }
	}

	record ObterRumor(ObjetoJson documento) implements ComandoJogo {
		public ObterRumor { documento = copiar(documento); }
	}

	record InvestigarRumorNoPorto(ObjetoJson documento) implements ComandoJogo {
		public InvestigarRumorNoPorto { documento = copiar(documento); }
	}

	record InvestigarRumorDireto(ObjetoJson documento) implements ComandoJogo {
		public InvestigarRumorDireto { documento = copiar(documento); }
	}

	record ReivindicarMissao(ObjetoJson documento) implements ComandoJogo {
		public ReivindicarMissao { documento = copiar(documento); }
	}

	record ProgressoMissao(ObjetoJson documento) implements ComandoJogo {
		public ProgressoMissao { documento = copiar(documento); }
	}

	record ConcluirMissao(ObjetoJson documento) implements ComandoJogo {
		public ConcluirMissao { documento = copiar(documento); }
	}

	record ContratarEspecialista(ObjetoJson documento) implements ComandoJogo {
		public ContratarEspecialista { documento = copiar(documento); }
		public Optional<CartaId> carta() {
			return CamposComando.id(documento, "carta").map(CartaId::de);
		}
	}

	record EnterrarOuro(ObjetoJson documento) implements ComandoJogo {
		public EnterrarOuro { documento = copiar(documento); }
		public Optional<Ouro> quantidade() { return CamposComando.ouro(numero("quantidade")); }
		public Optional<BigDecimal> quantidadeNumero() { return numero("quantidade"); }
	}

	record EnterrarOuroDireto(ObjetoJson documento) implements ComandoJogo {
		public EnterrarOuroDireto { documento = copiar(documento); }
		public Optional<Ouro> quantidade() { return CamposComando.ouro(numero("quantidade")); }
		public Optional<BigDecimal> quantidadeNumero() { return numero("quantidade"); }
	}

	record AcaoPortoDesconhecida(ObjetoJson documento) implements ComandoJogo {
		public AcaoPortoDesconhecida { documento = copiar(documento); }
	}

	record Desconhecida(ObjetoJson documento) implements ComandoJogo {
		public Desconhecida { documento = copiar(documento); }
	}
}
