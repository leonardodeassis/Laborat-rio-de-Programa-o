# Comparação entre JDBC e JPA/Hibernate

Respostas da etapa 2.4, com exemplos tirados deste projeto. A mesma funcionalidade (CRUD de livros)
existe nas duas versões: `dao/jdbc/LivroDAOJDBC.java` e `dao/jpa/LivroDAOJPA.java`.

## 1. Qual a principal diferença entre JDBC e JPA?

O **JDBC** é uma API de baixo nível para falar diretamente com o banco: o programador escreve o SQL,
preenche os parâmetros do `PreparedStatement` e converte cada linha do `ResultSet` em objeto, campo por campo.
Ele trabalha com o modelo **relacional** (tabelas, linhas e colunas).

O **JPA** é uma especificação de **mapeamento objeto-relacional (ORM)**: o programador trabalha com objetos
(`Livro`, `Emprestimo`) e descreve, com anotações, como eles se ligam às tabelas. O SQL é gerado pela
implementação do JPA.

No projeto, para inserir um livro o JDBC precisa de uma `String` com o `INSERT`, seis chamadas `setXxx` e a leitura
da chave gerada. No JPA basta `gerenciador.persist(livro)`.

## 2. Qual a função do Hibernate na implementação do JPA?

O JPA é apenas um conjunto de interfaces e regras (`EntityManager`, `@Entity`, JPQL...). Quem **faz o trabalho de
verdade** é uma implementação, e aqui ela é o **Hibernate** (o `persistence.xml` aponta para
`org.hibernate.jpa.HibernatePersistenceProvider`). O Hibernate:

- lê as anotações das entidades e monta o mapeamento com as tabelas;
- gera o SQL correto para o dialeto do MySQL (INSERT, UPDATE, SELECT, DELETE, JOINs);
- converte `ResultSet` em objetos e objetos em parâmetros;
- gerencia o contexto de persistência (quais objetos estão sendo monitorados) e a conexão/pool;
- traduz as consultas JPQL para SQL.

Como o código só usa a API do JPA, seria possível trocar o Hibernate por outra implementação (como o EclipseLink)
sem mudar os DAOs.

## 3. Quais são as vantagens de utilizar JPA/Hibernate?

- **Menos código repetitivo:** o `LivroDAOJPA` é bem menor que o `LivroDAOJDBC`, sem `ResultSet`, sem `converterParaLivro`
  e sem as constantes `SQL_...`.
- **Menos erros de digitação em SQL e de ordem de parâmetros:** o mapeamento fica em um lugar só, na entidade.
- **Foco no domínio:** as regras ficam nos objetos (`Livro.emprestarUmExemplar()`, `Emprestimo.registrarDevolucao()`)
  e o Hibernate cuida de gravar o resultado.
- **Relacionamentos:** `Emprestimo` aponta para `Livro` e `Usuario` por `@ManyToOne`; o Hibernate monta os JOINs.
- **Dirty checking:** em `LivroDAOJPA.atualizar` não existe `UPDATE`; basta alterar o objeto gerenciado e o Hibernate
  grava no commit. No empréstimo, a mudança de estoque do livro vai junto com o `INSERT` do empréstimo.
- **Portabilidade entre bancos:** o dialeto é descoberto automaticamente, e o JPQL não depende de um SQL específico.
- **Recursos prontos:** carregamento sob demanda (`LAZY`), controle de transação, bloqueio pessimista para o estoque
  (`PESSIMISTIC_WRITE`) e geração de tabelas (`hbm2ddl`).

## 4. Quais responsabilidades deixam de ser realizadas manualmente quando utilizamos um ORM?

- Escrever o SQL de operações básicas (INSERT, UPDATE, DELETE e SELECT por ID).
- Abrir e fechar `Connection`, `PreparedStatement` e `ResultSet` com `try-with-resources` em cada método.
- Preencher parâmetros um a um e ler colunas pelo nome.
- Converter linhas em objetos e objetos em linhas.
- Recuperar a chave gerada (`getGeneratedKeys`): o Hibernate já preenche o `id` do objeto depois do `persist`.
- Montar JOINs para carregar objetos relacionados.
- Decidir quais campos mudaram para montar o `UPDATE`.
- Criar as tabelas (opcional, com `hbm2ddl.auto`).

O que **continua** sendo responsabilidade do programador: modelar corretamente as entidades, definir as transações,
escolher quando buscar dados relacionados (`JOIN FETCH` para evitar `LazyInitializationException` e consultas
repetidas) e escrever as consultas mais específicas em JPQL.

## 5. Em quais situações JDBC pode ser mais adequado que JPA?

- **Consultas muito complexas ou otimizadas à mão:** relatórios com várias agregações, funções específicas do
  banco ou *hints* de desempenho.
- **Operações em lote com muitos registros** (cargas e migrações), em que criar um objeto por linha é caro.
- **Aplicações pequenas ou scripts simples**, nas quais configurar um ORM seria mais trabalhoso que o benefício.
- **Quando é preciso controle total** sobre o SQL executado e sobre o que trafega na rede.
- **Bancos legados** com esquema que não se encaixa bem no modelo de objetos (sem chave primária, por exemplo).
- **Situações em que o custo do ORM importa**: o Hibernate adiciona uma camada (memória, tempo de inicialização do
  `EntityManagerFactory`, curva de aprendizado).

Também vale lembrar que as duas abordagens podem conviver: o JPA permite executar SQL nativo quando necessário.

## 6. O padrão DAO continua sendo útil quando utilizamos JPA? Justifique.

**Sim.** Mesmo que o `EntityManager` já faça parte do trabalho de um DAO, o padrão continua trazendo benefícios:

- **Isola a tecnologia de persistência.** Os controllers dependem da interface `LivroDAO`, e não do `EntityManager`.
  Foi isso que permitiu manter o `LivroDAOJDBC` e criar o `LivroDAOJPA` sem alterar controllers ou views
  (a escolha é feita na `DAOFactory`).
- **Concentra as consultas JPQL** e o controle de transação em um único lugar, em vez de espalhá-los pelo sistema.
- **Facilita testes:** é simples trocar o DAO real por um falso (*mock*) nos testes do controller.
- **Traduz erros técnicos em erros do domínio:** os DAOs convertem exceções do JDBC ou do Hibernate em
  `PersistenciaException`, `IsbnDuplicadoException` e `LivroEmUsoException`, e o restante da aplicação não conhece
  `SQLException` nem `PersistenceException`.
- **Mantém o MVC organizado**, com cada camada com uma responsabilidade.

O que muda é o tamanho do DAO: com JPA ele fica mais enxuto, mas a camada em si continua fazendo sentido.
(Existem frameworks, como o Spring Data, que geram o DAO automaticamente, mas a ideia por trás é a mesma.)
