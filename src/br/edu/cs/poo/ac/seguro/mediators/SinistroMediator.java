package br.edu.cs.poo.ac.seguro.mediators;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import br.edu.cs.poo.ac.seguro.daos.ApoliceDAO;
import br.edu.cs.poo.ac.seguro.daos.SinistroDAO;
import br.edu.cs.poo.ac.seguro.daos.VeiculoDAO;
import br.edu.cs.poo.ac.seguro.entidades.Apolice;
import br.edu.cs.poo.ac.seguro.entidades.Sinistro;
import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.excecoes.ExcecaoValidacaoDados;

public class SinistroMediator {
    // Letras acentuadas dos literais usam escapes unicode para que as mensagens
    // sejam identicas qualquer que seja o charset usado na compilacao.
    private static final String MSG_DADOS_NAO_INFORMADOS = "Dados do sinistro devem ser informados";
    private static final String MSG_DATA_HORA_NAO_INFORMADA = "Data/hora do sinistro deve ser informada";
    private static final String MSG_DATA_HORA_FUTURA = "Data/hora do sinistro deve ser menor que a data/hora atual";
    private static final String MSG_PLACA_NAO_INFORMADA = "Placa do Ve\u00edculo deve ser informada";
    private static final String MSG_VEICULO_NAO_CADASTRADO = "Ve\u00edculo n\u00e3o cadastrado";
    private static final String MSG_USUARIO_NAO_INFORMADO = "Usu\u00e1rio do registro de sinistro deve ser informado";
    private static final String MSG_VALOR_INVALIDO = "Valor do sinistro deve ser maior que zero";
    private static final String MSG_TIPO_INVALIDO = "C\u00f3digo do tipo de sinistro inv\u00e1lido";
    private static final String MSG_SEM_APOLICE_VIGENTE = "N\u00e3o existe ap\u00f3lice vigente para o ve\u00edculo";
    private static final String MSG_VALOR_ACIMA_DO_SEGURADO = "Valor do sinistro n\u00e3o pode ultrapassar o valor m\u00e1ximo segurado constante na ap\u00f3lice";
    private static final String MSG_GRAVACAO_RECUSADA = "Cadastro de sinistro recusado pelo DAO";
    private static final int SEQUENCIAL_MAXIMO = 999;
    private static final String MSG_SEQUENCIAL_ESGOTADO = "Sequencial de sinistros esgotado para a ap\u00f3lice";

    private static final SinistroMediator INSTANCIA = new SinistroMediator();

    private final VeiculoDAO daoVeiculo = new VeiculoDAO();
    private final ApoliceDAO daoApolice = new ApoliceDAO();
    private final SinistroDAO daoSinistro = new SinistroDAO();

    private SinistroMediator() {
    }

    public static SinistroMediator getInstancia() {
        return INSTANCIA;
    }

    public String incluirSinistro(DadosSinistro dados, LocalDateTime dataHoraAtual)
            throws ExcecaoValidacaoDados {
        ExcecaoValidacaoDados excecao = new ExcecaoValidacaoDados();
        List<String> mensagens = excecao.getMensagens();
        if (dados == null) {
            mensagens.add(MSG_DADOS_NAO_INFORMADOS);
            throw excecao;
        }
        LocalDateTime agora = dataHoraAtual != null ? dataHoraAtual : LocalDateTime.now();
        LocalDateTime dataHoraSinistro = dados.getDataHoraSinistro();

        if (dataHoraSinistro == null) {
            mensagens.add(MSG_DATA_HORA_NAO_INFORMADA);
        } else if (!dataHoraSinistro.isBefore(agora)) {
            mensagens.add(MSG_DATA_HORA_FUTURA);
        }

        Veiculo veiculo = null;
        if (StringUtils.ehNuloOuBranco(dados.getPlaca())) {
            mensagens.add(MSG_PLACA_NAO_INFORMADA);
        } else {
            veiculo = daoVeiculo.buscar(dados.getPlaca());
            if (veiculo == null) {
                mensagens.add(MSG_VEICULO_NAO_CADASTRADO);
            }
        }

        if (StringUtils.ehNuloOuBranco(dados.getUsuarioRegistro())) {
            mensagens.add(MSG_USUARIO_NAO_INFORMADO);
        }
        BigDecimal valorSinistro = converterValorSinistro(dados.getValorSinistro());
        if (valorSinistro == null) {
            mensagens.add(MSG_VALOR_INVALIDO);
        }
        TipoSinistro tipo = TipoSinistro.getTipoSinistro(dados.getCodigoTipoSinistro());
        if (tipo == null) {
            mensagens.add(MSG_TIPO_INVALIDO);
        }

        // A apolice so pode ser procurada quando ha data/hora e veiculo validos.
        Apolice apolice = null;
        if (dataHoraSinistro != null && veiculo != null) {
            apolice = buscarApoliceVigente(veiculo.getPlaca(), dataHoraSinistro);
            if (apolice == null) {
                mensagens.add(MSG_SEM_APOLICE_VIGENTE);
            } else if (valorUltrapassaMaximoSegurado(valorSinistro, apolice)) {
                mensagens.add(MSG_VALOR_ACIMA_DO_SEGURADO);
            }
        }

        if (!mensagens.isEmpty()) {
            throw excecao;
        }

        int ultimoSequencial = maiorSequencial(apolice.getNumero());
        if (ultimoSequencial >= SEQUENCIAL_MAXIMO) {
            mensagens.add(MSG_SEQUENCIAL_ESGOTADO);
            throw excecao;
        }
        int sequencial = ultimoSequencial + 1;
        String numero = "S" + apolice.getNumero() + String.format(Locale.ROOT, "%03d", sequencial);
        Sinistro sinistro = new Sinistro(numero, veiculo, dataHoraSinistro, agora,
                dados.getUsuarioRegistro(), valorSinistro, tipo);
        sinistro.setNumeroApolice(apolice.getNumero());
        sinistro.setSequencial(sequencial);
        if (!daoSinistro.incluir(sinistro)) {
            mensagens.add(MSG_GRAVACAO_RECUSADA);
            throw excecao;
        }
        return numero;
    }

    private Apolice buscarApoliceVigente(String placa, LocalDateTime dataHoraSinistro) {
        for (Apolice apolice : daoApolice.buscarTodos()) {
            if (apolice.getVeiculo() != null && placa.equals(apolice.getVeiculo().getPlaca())
                    && estaVigente(apolice, dataHoraSinistro)) {
                return apolice;
            }
        }
        return null;
    }

    // A vigencia e de 1 ano a partir da data de inicio (o dia do aniversario ja nao conta).
    private boolean estaVigente(Apolice apolice, LocalDateTime dataHora) {
        LocalDate inicio = apolice.getDataInicioVigencia();
        if (inicio == null) {
            return false;
        }
        return !dataHora.isBefore(inicio.atStartOfDay())
                && dataHora.isBefore(inicio.plusYears(1).atStartOfDay());
    }

    private BigDecimal converterValorSinistro(double valor) {
        if (!Double.isFinite(valor) || valor <= 0) {
            return null;
        }
        BigDecimal decimal = BigDecimal.valueOf(valor).stripTrailingZeros();
        // Os valores inteiros ja gravados usam escala zero.
        return decimal.scale() < 0 ? decimal.setScale(0) : decimal;
    }

    private boolean valorUltrapassaMaximoSegurado(BigDecimal valorSinistro, Apolice apolice) {
        BigDecimal maximo = apolice.getValorMaximoSegurado();
        return valorSinistro != null && maximo != null && valorSinistro.compareTo(maximo) > 0;
    }

    private int maiorSequencial(String numeroApolice) {
        List<Sinistro> daApolice = new ArrayList<>();
        for (Sinistro sinistro : daoSinistro.buscarTodos()) {
            if (numeroApolice.equals(sinistro.getNumeroApolice())) {
                daApolice.add(sinistro);
            }
        }
        if (daApolice.isEmpty()) {
            return 0;
        }
        Collections.sort(daApolice, new ComparadorSinistroSequencial());
        return daApolice.get(daApolice.size() - 1).getSequencial();
    }
}
