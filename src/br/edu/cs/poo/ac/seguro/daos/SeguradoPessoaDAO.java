package br.edu.cs.poo.ac.seguro.daos;

import br.edu.cs.poo.ac.seguro.entidades.SeguradoPessoa;

/*
 * As classes Segurado e SeguradoPessoa devem implementar Serializable.
 */
public class SeguradoPessoaDAO extends SeguradoDAO<SeguradoPessoa> {
	@Override
	public Class<SeguradoPessoa> getClasseEntidade() {
		return SeguradoPessoa.class;
	}

	@Override
	public SeguradoPessoa buscar(String cpf) {
		return super.buscar(cpf);
	}
}
