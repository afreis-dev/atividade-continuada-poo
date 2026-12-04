package br.edu.cs.poo.ac.seguro.daos;

import java.io.Serializable;
import java.lang.reflect.Array;

import br.edu.cesarschool.next.oo.persistenciaobjetos.CadastroObjetos;
import br.edu.cs.poo.ac.seguro.entidades.Registro;

public abstract class DAOGenerico<T extends Registro> {
    private final CadastroObjetos cadastro;

    public DAOGenerico() {
        cadastro = new CadastroObjetos(getClasseEntidade());
    }

    public abstract Class<T> getClasseEntidade();

    public T buscar(String id) {
        return getClasseEntidade().cast(cadastro.buscar(id));
    }

    public boolean incluir(T reg) {
        if (buscar(reg.getIdUnico()) != null) {
            return false;
        }
        cadastro.incluir(reg, reg.getIdUnico());
        return true;
    }

    public boolean alterar(T reg) {
        if (buscar(reg.getIdUnico()) == null) {
            return false;
        }
        cadastro.alterar(reg, reg.getIdUnico());
        return true;
    }

    public boolean excluir(String id) {
        if (buscar(id) == null) {
            return false;
        }
        cadastro.excluir(id);
        return true;
    }

    public T[] buscarTodos() {
        Serializable[] objetos = cadastro.buscarTodos();
        Class<T> tipo = getClasseEntidade();
        // O array precisa ter o tipo concreto da entidade, inclusive quando vazio.
        @SuppressWarnings("unchecked")
        T[] registros = (T[]) Array.newInstance(tipo, objetos.length);
        for (int i = 0; i < objetos.length; i++) {
            registros[i] = tipo.cast(objetos[i]);
        }
        return registros;
    }
}
