package br.edu.cs.poo.ac.seguro.mediators;

import java.time.LocalDate;
import br.edu.cs.poo.ac.seguro.daos.SeguradoPessoaDAO;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoPessoa;

public class SeguradoPessoaMediator {
    private static final SeguradoPessoaMediator INSTANCIA = new SeguradoPessoaMediator();
    private final SeguradoMediator seguradoMediator = SeguradoMediator.getInstancia();
    private final SeguradoPessoaDAO seguradoPessoaDAO = new SeguradoPessoaDAO();

    private SeguradoPessoaMediator() {
    }

    public static SeguradoPessoaMediator getInstancia() {
        return INSTANCIA;
    }

    public String validarCpf(String cpf) {
        if (StringUtils.ehNuloOuBranco(cpf)) {
            return "CPF deve ser informado";
        }
        if (cpf.length() != 11) {
            return "CPF deve ter 11 caracteres";
        }
        if (!StringUtils.temSomenteNumeros(cpf)) {
            return "CPF deve ter formato NNNNNNNNNNN";
        }
        if (!ValidadorCpfCnpj.ehCpfValido(cpf)) {
            return "CPF com dígito inválido";
        }
        return null;
    }

    public String validarRenda(double renda) {
        return renda < 0 ? "Renda deve ser maior ou igual à zero" : null;
    }

    public String validarSeguradoPessoa(SeguradoPessoa seg) {
        if (seg == null) {
            return "Segurado pessoa deve ser informado";
        }
        String mensagem = seguradoMediator.validarNome(seg.getNome());
        if (mensagem != null) {
            return mensagem;
        }
        mensagem = seguradoMediator.validarEndereco(seg.getEndereco());
        if (mensagem != null) {
            return mensagem;
        }
        LocalDate dataNascimento = seg.getDataNascimento();
        if (dataNascimento == null) {
            return "Data do nascimento deve ser informada";
        }
        mensagem = seguradoMediator.validarDataCriacao(dataNascimento);
        if (mensagem != null) {
            return mensagem.replace("Data da criação", "Data do nascimento");
        }
        mensagem = validarCpf(seg.getCpf());
        if (mensagem != null) {
            return mensagem;
        }
        return validarRenda(seg.getRenda());
    }

    public String incluirSeguradoPessoa(SeguradoPessoa seg) {
        String mensagem = validarSeguradoPessoa(seg);
        if (mensagem != null) {
            return mensagem;
        }
        if (seguradoPessoaDAO.buscar(seg.getCpf()) != null) {
            return "CPF do segurado pessoa já existente";
        }
        seguradoPessoaDAO.incluir(seg);
        return null;
    }

    public String alterarSeguradoPessoa(SeguradoPessoa seg) {
        String mensagem = validarSeguradoPessoa(seg);
        if (mensagem != null) {
            return mensagem;
        }
        if (seguradoPessoaDAO.buscar(seg.getCpf()) == null) {
            return "CPF do segurado pessoa não existente";
        }
        seguradoPessoaDAO.alterar(seg);
        return null;
    }

    public String excluirSeguradoPessoa(String cpf) {
        return seguradoPessoaDAO.excluir(cpf) ? null : "CPF do segurado pessoa não existente";
    }

    public SeguradoPessoa buscarSeguradoPessoa(String cpf) {
        return seguradoPessoaDAO.buscar(cpf);
    }
}
