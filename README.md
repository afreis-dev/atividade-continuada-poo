# Atividade Continuada de POO — 2026.2

Projeto acadêmico de Programação Orientada a Objetos da disciplina POO 2026.2. O domínio escolhido pelo material da atividade é um sistema de seguros, com cadastro de segurados, veículos, apólices e sinistros.

Este README documenta o contexto da atividade, os requisitos consultados, o que existe no projeto e o formato pedido para as entregas. Ele é documentação do repositório GitHub e não faz parte do ZIP de entrega ao Classroom.

## Integrantes

- Arthur Filipe Silva dos Reis
- Matheus Assis de Souza Jácome

Os nomes também estão registrados em dupla.txt. Não há uma divisão individual de classes registrada neste projeto; por isso, este documento não atribui pacotes específicos a cada integrante.

## Contexto e objetivo

A atividade aplica conceitos de POO em Java ao domínio de seguros: modelagem de entidades, encapsulamento, herança, persistência em disco, operações CRUD, validação de regras de cadastro e organização em camadas. As especificações consultadas no Classroom tratam de entidades, DAOs, mediators e telas.

Na segunda unidade, o foco passa a ser polimorfismo, classes abstratas e interfaces: a relação entre Veiculo e Segurado é simplificada, o DAO é generalizado a partir de uma interface comum e é implementado o registro de sinistros.

## Requisitos consultados do professor

### Classes de entidade

As entidades pertencem ao pacote br.edu.cs.poo.ac.seguro.entidades. A especificação pede classes com atributos, construtores e métodos de acesso, além de herança entre Segurado e suas especializações. Parte dos getters, setters e construtores deve ser implementada manualmente; outras classes usam Lombok conforme indicado no material.

TipoSinistro deve representar os tipos colisão, incêndio, furto, enchente e depredação, cada um com código e nome, e permitir obter o tipo pelo código. Apolice e Sinistro precisam de um número identificador usado pelos DAOs. Os construtores que recebem o número (e, em Apolice, a data de início de vigência) são os usados pelos testes da segunda unidade; os construtores anteriores foram mantidos como sobrecarga.

### DAOs e persistência

Os DAOs pertencem ao pacote br.edu.cs.poo.ac.seguro.daos. A especificação pede busca, inclusão, alteração e exclusão para as entidades persistidas, seguindo o modelo fornecido para SeguradoPessoaDAO. A biblioteca PersistenciaObjetos é usada para armazenar e recuperar objetos em disco.

As chaves usadas nas operações são CPF para segurado pessoa, CNPJ para segurado empresa, placa para veículo e número para apólice e sinistro. A especificação também solicita testes automatizados para os DAOs de apólice e sinistro.

### Mediators e validação

Os mediators pertencem ao pacote br.edu.cs.poo.ac.seguro.mediators e coordenam as validações e operações dos cadastros. SeguradoMediator reúne as regras comuns; SeguradoPessoaMediator e SeguradoEmpresaMediator validam os dados específicos e delegam as regras compartilhadas. Os três devem seguir o padrão Singleton.

O material também pede StringUtils para verificações de texto e ValidadorCpfCnpj para validar documentos. Os mediators de pessoa e empresa oferecem operações de validação completa, busca, inclusão, alteração e exclusão.

### Segunda unidade

A especificação da segunda unidade foi organizada em melhorias sucessivas:

1. Polimorfismo entre Veiculo e Segurado: Segurado passa a ser abstrata e ganha o método abstrato isEmpresa(), verdadeiro somente para segurado empresa. Veiculo troca os dois atributos de proprietário por um único atributo proprietario, do tipo Segurado.
2. Generalização do DAO: a interface Registro, no pacote de entidades, herda de Serializable e declara getIdUnico(). Segurado, Veiculo, Apolice e Sinistro a implementam, com CPF ou CNPJ, placa e número como identificadores. DAOGenerico torna-se abstrata, com o método abstrato getClasseEntidade(), e passa a prover o CRUD e a busca de todos os registros para as suas subclasses.
3. DAO único para segurado: a classe abstrata SeguradoDAO estende DAOGenerico, e SeguradoEmpresaDAO e SeguradoPessoaDAO herdam dela, cada uma com um método buscar que retorna o seu tipo específico.
4. Sinistro: novos atributos sequencial e numeroApolice, com métodos de acesso públicos e fora do construtor.
5. SinistroMediator: o mediator de sinistro, também Singleton, recebe um DadosSinistro e a data/hora atual e devolve o número do sinistro registrado. Os erros de validação são acumulados em ExcecaoValidacaoDados, do pacote br.edu.cs.poo.ac.seguro.excecoes, lançada quando o sinistro não é gerado. O sinistro só é registrado se houver apólice vigente para o veículo na data do sinistro (vigência de um ano a partir da data de início) e se o valor não ultrapassar o valor máximo segurado da apólice. O número tem o formato "S" + número da apólice + sequencial de três dígitos, calculado a partir do maior sequencial já gravado para a apólice, com ordenação feita por ComparadorSinistroSequencial.

### Telas

O material de telas pede interfaces gráficas feitas com Swing, no pacote br.edu.cs.poo.ac.seguro.telas, com campos adequados ao tipo de dado e uso de mediators para consultar e atualizar cadastros.

O projeto de trabalho local contém telas de cadastro de segurado pessoa e segurado empresa, além de um formulário reutilizável para endereço. O manual da Entrega 02 orienta deixar o pacote de telas fora do ZIP.

## O que está implementado no projeto

### Entidades

O pacote de entidades contém:

- CategoriaVeiculo, PrecoAno e PrecosAnosCategoria, usados para representar categorias de veículos e preços por ano.
- TipoSinistro, com os tipos de sinistro enumerados pela especificação.
- Endereco, com logradouro, CEP, número, complemento, país, estado e cidade.
- Registro, interface que herda de Serializable e declara getIdUnico(), implementada pelas entidades persistidas.
- Segurado, classe abstrata com dados comuns, endereço, data de criação e bônus; inclui cálculo de idade, operações de crédito e débito de bônus e o método abstrato isEmpresa().
- SeguradoPessoa, que herda de Segurado e inclui CPF (identificador único), renda e data de nascimento; não é empresa.
- SeguradoEmpresa, que herda de Segurado e inclui CNPJ (identificador único), faturamento, indicador de locadora e data de abertura; é empresa.
- Veiculo, com placa (identificador único), ano, categoria e um único proprietário do tipo Segurado.
- Apolice, com número (identificador único), veículo, franquia, prêmio, valor máximo segurado e data de início de vigência.
- Sinistro, com número (identificador único), veículo, datas do sinistro e do registro, usuário responsável, valor, tipo, número da apólice de cobertura e sequencial.

### DAOs

A classe abstrata `DAOGenerico<T extends Registro>` implementa o CRUD com o identificador de `Registro.getIdUnico()`. O parâmetro `T` define o tipo aceito por `incluir` e `alterar`, o retorno de `buscar` e o tipo dos elementos do array devolvido por `buscarTodos`. Por exemplo, em `VeiculoDAO`, uma busca por placa devolve um `Veiculo` e a busca de todos devolve um `Veiculo[]`.

`SeguradoDAO<T extends Segurado>` é a base dos DAOs de pessoa e empresa. Cada um aceita apenas o respectivo tipo de segurado. `VeiculoDAO`, `ApoliceDAO` e `SinistroDAO` especializam `DAOGenerico` diretamente. Cada DAO fornece a classe da entidade em `getClasseEntidade()` para a biblioteca de persistência.

### Mediators e utilitários

O pacote de mediators contém:

- SeguradoMediator, com validações comuns de nome, endereço e data, além do ajuste de débito de bônus.
- SeguradoPessoaMediator, com validação de CPF e renda, validação completa do cadastro e operações de busca e CRUD.
- SeguradoEmpresaMediator, com validação de CNPJ e faturamento, validação completa do cadastro e operações de busca e CRUD.
- StringUtils, com verificações de texto nulo ou em branco e de conteúdo numérico.
- ValidadorCpfCnpj, com validações de CPF e CNPJ.
- SinistroMediator, Singleton que valida os dados de um sinistro, procura a apólice vigente do veículo e grava o mesmo valor decimal usado na comparação com o limite segurado. A numeração vai de `001` a `999` por apólice. Ao atingir `999`, o próximo cadastro nessa apólice lança `ExcecaoValidacaoDados`.
- DadosSinistro, com placa, data/hora do sinistro, usuário do registro, valor e código do tipo de sinistro, recebido pelo SinistroMediator.
- ComparadorSinistroSequencial, que ordena sinistros pelo sequencial.

### Exceções

O pacote br.edu.cs.poo.ac.seguro.excecoes contém ExcecaoValidacaoDados, exceção que acumula as mensagens de validação em uma lista, acessada por getMensagens().

### Telas e testes de apoio

Na cópia local usada para desenvolvimento também existem EnderecoForm, TelaCadastroSeguradoPessoa e TelaCadastroSeguradoEmpresa, implementadas com Swing e conectadas aos respectivos mediators. As ações disponíveis nos formulários de cadastro são busca, inclusão, alteração e exclusão.

O projeto local também contém o pacote de testes e classes auxiliares fornecidas ou preparadas para desenvolvimento, incluindo testes de entidades, mediators e DAOs, entre eles TesteDAOGenerico2 e TesteSinistroMediator, fornecidos para a segunda unidade. Esses arquivos não fazem parte do pacote oficial de entrega conforme o manual.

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
        excecoes/
        mediators/

O ZIP incluído no repositório mantém a estrutura pedida pelo manual: uma pasta AtividadeContinuada contendo src e dupla.txt. Dentro de src ficam somente os pacotes daos, entidades, excecoes e mediators, e esses pacotes contêm arquivos Java.

README.md, .gitattributes e .gitignore são arquivos de documentação e organização do repositório GitHub; não são inseridos no ZIP de entrega.

## Conteúdo exigido para a entrega

O manual solicita um único arquivo ZIP válido, nomeado com o nome e último sobrenome de quem fará a entrega. Para esta dupla, o arquivo preparado é ArthurReis.zip.

Conteúdo do ZIP:

- AtividadeContinuada/src/br/edu/cs/poo/ac/seguro/daos
- AtividadeContinuada/src/br/edu/cs/poo/ac/seguro/entidades
- AtividadeContinuada/src/br/edu/cs/poo/ac/seguro/excecoes
- AtividadeContinuada/src/br/edu/cs/poo/ac/seguro/mediators
- AtividadeContinuada/dupla.txt, com os dois nomes completos, um por linha

O manual orienta deixar fora do ZIP: bin, dependências JAR, arquivos auxiliares do Eclipse, pacote de testes e pacote de telas. A orientação se refere ao pacote de entrega; não significa que os testes ou telas não possam existir no ambiente local de desenvolvimento.

## Estado de validação

Os 28 fontes Java extraídos de `ArthurReis.zip` compilaram com o JDK 17 e as bibliotecas do projeto. Os 119 testes locais passaram contra essas classes, incluindo `TesteDAOGenerico2` e `TesteSinistroMediator`. Os testes de regressão cobrem a recusa do DAO por número ocupado, a gravação exata no limite da apólice e o esgotamento da numeração após `999`. Os 10 testes da versão original de `TesteSinistroMediator`, compilada em Windows-1252, também passaram. Uma verificação adicional confirmou o tipo dos arrays de busca e a rejeição, pelo compilador, de uma tentativa de incluir um `SeguradoEmpresa` em `SeguradoPessoaDAO`.

Antes da entrega no Classroom, a dupla deve abrir o projeto no Eclipse com Java 17, executar os testes disponibilizados pelo professor, corrigir eventuais erros de compilação e revisar o conteúdo e o nome do ZIP. Apenas um integrante deve enviar o arquivo, conforme o manual.
