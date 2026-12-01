# Biblioteca "Conhecimento para Todos" - Entrega 1

Aplicação desktop em Java Swing para gerenciar o acervo de uma biblioteca comunitária.
Usa JDBC com MySQL e os padrões MVC, DAO, Factory e Singleton.

## Requisitos

- JDK 17 ou superior (o projeto foi configurado com o JDK 21)
- MySQL 8 em execução em `localhost:3306`
- Driver JDBC do MySQL (Connector/J), veja `lib/LEIA-ME.txt`

## Como executar

1. **Banco de dados:** execute o script `database/biblioteca_db.sql` no MySQL
   (cria o banco `biblioteca_db`, as tabelas e os dados de teste).
2. **Driver:** coloque o `.jar` do Connector/J na pasta `lib/` e adicione-o como biblioteca do projeto
   (IntelliJ: *File > Project Structure > Libraries > + > Java*).
3. **Conexão:** por padrão a aplicação usa o usuário `root` com senha vazia. Se o seu MySQL for diferente,
   defina as variáveis de ambiente `BIBLIOTECA_DB_USUARIO`, `BIBLIOTECA_DB_SENHA` e, se necessário,
   `BIBLIOTECA_DB_URL`. Assim não é preciso alterar o código.
4. **Execução:** rode a classe `Main` (pasta `src`).

## Usuários de teste

| E-mail                      | Senha            |
|-----------------------------|------------------|
| `admin@biblioteca.com`      | `admin123`       |
| `voluntario@biblioteca.com` | `voluntario123`  |

### Cadastrando um novo usuário

As senhas ficam no banco como hash PBKDF2 com salt. Para gerar o hash de uma senha:

```
java -cp out/production/"Gerenciamento de Biblioteca" util.GeradorDeHash minhaSenha
```

Depois use o resultado em um `INSERT INTO usuario (nome, email, senha) VALUES (...)`.

## Funcionalidades

- **Login** com validação no banco e mensagem para credenciais inválidas.
- **Livros:** cadastrar, listar, consultar por ID, pesquisar por título ou autor, atualizar e excluir.
- Validação dos dados na tela de livros (campos obrigatórios, tamanhos, ano, quantidade e ISBN duplicado).

## Estrutura

```
src
├── Main.java
├── model        Usuario, Livro
├── view         LoginView, MenuPrincipalView, LivroView
├── controller   LoginController, MenuPrincipalController, LivroController
├── dao          UsuarioDAO, LivroDAO
├── factory      ConnectionFactory
├── database     DatabaseConnection
├── exception    ValidacaoException
└── util         SenhaUtil, GeradorDeHash
database/biblioteca_db.sql
```
