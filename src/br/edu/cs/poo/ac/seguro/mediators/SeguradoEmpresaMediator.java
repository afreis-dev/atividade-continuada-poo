package br.edu.cs.poo.ac.seguro.mediators;

import java.time.LocalDate;
import br.edu.cs.poo.ac.seguro.daos.SeguradoEmpresaDAO;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoEmpresa;

public class SeguradoEmpresaMediator {
    private static final SeguradoEmpresaMediator INSTANCIA = new SeguradoEmpresaMediator();
    private final SeguradoMediator seguradoMediator = SeguradoMediator.getInstancia();
    private final SeguradoEmpresaDAO seguradoEmpresaDAO = new SeguradoEmpresaDAO();

    private SeguradoEmpresaMediator() {
    }

    public static SeguradoEmpresaMediator getInstancia() {
        return INSTANCIA;
    }

    public String validarCnpj(String cnpj) {
        if (StringUtils.ehNuloOuBranco(cnpj)) {
            return "CNPJ deve ser informado";
        }
        if (cnpj.length() != 14) {
            return "CNPJ deve ter 14 caracteres";
        }
        if (!StringUtils.temSomenteNumeros(cnpj)) {
            return "CNPJ deve ter formato NNNNNNNNNNNNNN";
        }
        if (!ValidadorCpfCnpj.ehCnpjValido(cnpj)) {
            return "CNPJ com dígito inválido";
        }
        return null;
    }

    public String validarFaturamento(double faturamento) {
        return faturamento <= 0 ? "Faturamento deve ser maior que zero" : null;
    }

    public String validarSeguradoEmpresa(SeguradoEmpresa seg) {
        if (seg == null) {
            return "Segurado empresa deve ser informado";
        }
        String mensagem = seguradoMediator.validarNome(seg.getNome());
        if (mensagem != null) {
            return mensagem;
        }
        mensagem = seguradoMediator.validarEndereco(seg.getEndereco());
        if (mensagem != null) {
            return mensagem;
        }
        LocalDate dataAbertura = seg.getDataAbertura();
        if (dataAbertura == null) {
            return "Data da abertura deve ser informada";
        }
        mensagem = seguradoMediator.validarDataCriacao(dataAbertura);
        if (mensagem != null) {
            return mensagem.replace("Data da criação", "Data da abertura");
        }
        mensagem = validarCnpj(seg.getCnpj());
        if (mensagem != null) {
            return mensagem;
        }
        return validarFaturamento(seg.getFaturamento());
    }

    public String incluirSeguradoEmpresa(SeguradoEmpresa seg) {
        String mensagem = validarSeguradoEmpresa(seg);
        if (mensagem != null) {
            return mensagem;
        }
        if (seguradoEmpresaDAO.buscar(seg.getCnpj()) != null) {
            return "CNPJ do segurado empresa já existente";
        }
        seguradoEmpresaDAO.incluir(seg);
        return null;
    }

    public String alterarSeguradoEmpresa(SeguradoEmpresa seg) {
        String mensagem = validarSeguradoEmpresa(seg);
        if (mensagem != null) {
            return mensagem;
        }
        if (seguradoEmpresaDAO.buscar(seg.getCnpj()) == null) {
            return "CNPJ do segurado empresa não existente";
        }
        seguradoEmpresaDAO.alterar(seg);
        return null;
    }

    public String excluirSeguradoEmpresa(String cnpj) {
        return seguradoEmpresaDAO.excluir(cnpj) ? null : "CNPJ do segurado empresa não existente";
    }

    public SeguradoEmpresa buscarSeguradoEmpresa(String cnpj) {
        return seguradoEmpresaDAO.buscar(cnpj);
    }
}
