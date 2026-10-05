# Atividade Continuada de POO — 2026.2

Projeto acadêmico de Programação Orientada a Objetos da disciplina POO 2026.2. O domínio escolhido pelo material da atividade é um sistema de seguros, com cadastro de segurados, veículos, apólices e sinistros.

Este README documenta o contexto da atividade, os requisitos consultados, o que existe no projeto e o formato pedido para a Entrega 01. Ele é documentação do repositório GitHub e não faz parte do ZIP de entrega ao Classroom.

## Integrantes

- Arthur Filipe Silva dos Reis
- Matheus Assis da Souza Jácome

Os nomes também estão registrados em dupla.txt. Não há uma divisão individual de classes registrada neste projeto; por isso, este documento não atribui pacotes específicos a cada integrante.

## Contexto e objetivo

A atividade aplica conceitos de POO em Java ao domínio de seguros: modelagem de entidades, encapsulamento, herança, persistência em disco, operações CRUD, validação de regras de cadastro e organização em camadas. As especificações consultadas no Classroom tratam de entidades, DAOs, mediators e telas.

## Requisitos consultados do professor

### Classes de entidade

As entidades pertencem ao pacote br.edu.cs.poo.ac.seguro.entidades. A especificação pede classes com atributos, construtores e métodos de acesso, além de herança entre Segurado e suas especializações. Parte dos getters, setters e construtores deve ser implementada manualmente; outras classes usam Lombok conforme indicado no material.

TipoSinistro deve representar os tipos colisão, incêndio, furto, enchente e depredação, cada um com código e nome, e permitir obter o tipo pelo código. Apolice e Sinistro também precisam de um número identificador usado pelos DAOs, sem modificar os construtores originais para receber esse número.

### DAOs e persistência

Os DAOs pertencem ao pacote br.edu.cs.poo.ac.seguro.daos. A especificação pede busca, inclusão, alteração e exclusão para as entidades persistidas, seguindo o modelo fornecido para SeguradoPessoaDAO. A biblioteca PersistenciaObjetos é usada para armazenar e recuperar objetos em disco.

As chaves usadas nas operações são CPF para segurado pessoa, CNPJ para segurado empresa, placa para veículo e número para apólice e sinistro. A especificação também solicita testes automatizados para os DAOs de apólice e sinistro.

### Mediators e validação

Os mediators pertencem ao pacote br.edu.cs.poo.ac.seguro.mediators e coordenam as validações e operações dos cadastros. SeguradoMediator reúne as regras comuns; SeguradoPessoaMediator e SeguradoEmpresaMediator validam os dados específicos e delegam as regras compartilhadas. Os três devem seguir o padrão Singleton.

O material também pede StringUtils para verificações de texto e ValidadorCpfCnpj para validar documentos. Os mediators de pessoa e empresa oferecem operações de validação completa, busca, inclusão, alteração e exclusão.

### Telas

O material de telas pede interfaces gráficas feitas com Swing, no pacote br.edu.cs.poo.ac.seguro.telas, com campos adequados ao tipo de dado e uso de mediators para consultar e atualizar cadastros.

O projeto de trabalho local contém telas de cadastro de segurado pessoa e segurado empresa, além de um formulário reutilizável para endereço. A especificação do manual da Entrega 01 determina que o pacote de telas fique fora do ZIP dessa entrega.

## O que está implementado no projeto

### Entidades

O pacote de entidades contém:

- CategoriaVeiculo, PrecoAno e PrecosAnosCategoria, usados para representar categorias de veículos e preços por ano.
- TipoSinistro, com os tipos de sinistro enumerados pela especificação.
- Endereco, com logradouro, CEP, número, complemento, país, estado e cidade.
- Segurado, com dados comuns, endereço, data de criação e bônus; inclui cálculo de idade e operações de crédito e débito de bônus.
- SeguradoPessoa, que herda de Segurado e inclui CPF, renda e data de nascimento.
- SeguradoEmpresa, que herda de Segurado e inclui CNPJ, faturamento, indicador de locadora e data de abertura.
- Veiculo, com placa, ano, categoria e referências aos proprietários pessoa ou empresa.
- Apolice, com veículo, franquia, prêmio e valor máximo segurado, além do identificador usado na persistência.
- Sinistro, com número, veículo, datas do sinistro e do registro, usuário responsável, valor e tipo.

### DAOs

O pacote de DAOs contém DAOGenerico e os DAOs de segurado pessoa, segurado empresa, veículo, apólice e sinistro. Cada DAO oferece as operações CRUD previstas, usando a chave própria do registro e a camada de persistência fornecida pelo material da disciplina.

### Mediators e utilitários

O pacote de mediators contém:

- SeguradoMediator, com validações comuns de nome, endereço e data, além do ajuste de débito de bônus.
- SeguradoPessoaMediator, com validação de CPF e renda, validação completa do cadastro e operações de busca e CRUD.
- SeguradoEmpresaMediator, com validação de CNPJ e faturamento, validação completa do cadastro e operações de busca e CRUD.
- StringUtils, com verificações de texto nulo ou em branco e de conteúdo numérico.
- ValidadorCpfCnpj, com validações de CPF e CNPJ.

### Telas e testes de apoio

Na cópia local usada para desenvolvimento também existem EnderecoForm, TelaCadastroSeguradoPessoa e TelaCadastroSeguradoEmpresa, implementadas com Swing e conectadas aos respectivos mediators. As ações disponíveis nos formulários de cadastro são busca, inclusão, alteração e exclusão.

O projeto local também contém o pacote de testes e classes auxiliares fornecidas ou preparadas para desenvolvimento, incluindo testes de entidades, mediators e DAOs. Esses arquivos não fazem parte do pacote oficial da Entrega 01 conforme o manual.

## Organização das camadas

A organização conceitual usada é:

    Tela Swing → Mediator → DAO → PersistenciaObjetos → arquivos de dados

As entidades representam os dados e as relações do domínio. Os mediators centralizam as regras de validação e coordenam as operações. Os DAOs cuidam do acesso à persistência.

## Ambiente de desenvolvimento

- Java SE 17, conforme orientação do professor.
- Eclipse com nível de compilador, source e target configurados para 17.
- JUnit 5 para executar os testes durante o desenvolvimento.
- Lombok e PersistenciaObjetos.jar necessários para compilar as partes correspondentes.

O manual de entrega pede que dependências, arquivos do Eclipse, pasta bin e pacote de testes não sejam incluídos no ZIP. Para montar um ambiente local a partir deste repositório, obtenha as dependências pelos materiais do Classroom, configure o projeto para Java 17 e adicione os JARs ao Build Path do Eclipse. Os testes também precisam ser obtidos ou mantidos localmente para serem executados.

## Estrutura do repositório

    README.md
    .gitattributes
    .gitignore
    dupla.txt
    ArthurReis.zip
    src/
      br/edu/cs/poo/ac/seguro/
        daos/
        entidades/
        mediators/

O ZIP incluído no repositório mantém a estrutura pedida pelo manual: uma pasta AtividadeContinuada contendo src e dupla.txt. Dentro de src ficam somente os pacotes daos, entidades e mediators, e esses pacotes contêm arquivos Java.

README.md, .gitattributes e .gitignore são arquivos de documentação e organização do repositório GitHub; não são inseridos no ZIP de entrega.

## Conteúdo exigido para a Entrega 01

O manual solicita um único arquivo ZIP válido, nomeado com o nome e último sobrenome de quem fará a entrega. Para esta dupla, o arquivo preparado é ArthurReis.zip.

Conteúdo do ZIP:

- AtividadeContinuada/src/br/edu/cs/poo/ac/seguro/daos
- AtividadeContinuada/src/br/edu/cs/poo/ac/seguro/entidades
- AtividadeContinuada/src/br/edu/cs/poo/ac/seguro/mediators
- AtividadeContinuada/dupla.txt, com os dois nomes completos, um por linha

O manual orienta deixar fora do ZIP: bin, dependências JAR, arquivos auxiliares do Eclipse, pacote de testes e pacote de telas. A orientação se refere ao pacote da Entrega 01; não significa que os testes ou telas não possam existir no ambiente local de desenvolvimento.

## Estado de validação

Foi conferida a estrutura e a integridade do arquivo ZIP. Isso confirma que o arquivo pode ser aberto, mas não comprova que o corretor automático aprovará o projeto. Não há um resultado final confirmado de execução de toda a suíte JUnit neste registro; portanto, este README não declara os testes como aprovados.

Antes da entrega no Classroom, a dupla deve abrir o projeto no Eclipse com Java 17, executar os testes disponibilizados pelo professor, corrigir eventuais erros de compilação e revisar o conteúdo e o nome do ZIP. Apenas um integrante deve enviar o arquivo, conforme o manual.
