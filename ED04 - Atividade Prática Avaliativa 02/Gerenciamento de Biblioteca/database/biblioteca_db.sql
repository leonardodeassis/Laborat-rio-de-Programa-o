-- ============================================================
-- Biblioteca Conhecimento para Todos - Script do banco de dados
-- Execute este script inteiro no MySQL (Workbench ou linha de comando).
-- ============================================================

-- Garante que os acentos dos dados de teste sejam gravados corretamente.
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS biblioteca_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE biblioteca_db;

-- ------------------------------------------------------------
-- Tabelas
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    nome  VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL   -- hash PBKDF2 (formato iteracoes:salt:hash), nunca a senha pura
);

CREATE TABLE IF NOT EXISTS livro (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    titulo         VARCHAR(150) NOT NULL,
    autor          VARCHAR(100) NOT NULL,
    editora        VARCHAR(100) NOT NULL,
    ano_publicacao INT          NOT NULL,
    isbn           VARCHAR(20)  NOT NULL UNIQUE,
    quantidade     INT          NOT NULL
);

-- Um emprestimo liga um livro a um usuario responsavel.
-- A situacao e EM_ANDAMENTO ou DEVOLVIDO; a data efetiva fica nula ate a devolucao.
-- Quem ja tem o banco da entrega 1 pode executar apenas este bloco.
CREATE TABLE IF NOT EXISTS emprestimo (
    id                      INT AUTO_INCREMENT PRIMARY KEY,
    livro_id                INT         NOT NULL,
    usuario_id              INT         NOT NULL,
    data_emprestimo         DATE        NOT NULL,
    data_prevista_devolucao DATE        NOT NULL,
    data_efetiva_devolucao  DATE        NULL,
    situacao                VARCHAR(20) NOT NULL,
    CONSTRAINT fk_emprestimo_livro   FOREIGN KEY (livro_id)   REFERENCES livro (id),
    CONSTRAINT fk_emprestimo_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);

-- ------------------------------------------------------------
-- Usuarios para teste (os hashes foram gerados com util.GeradorDeHash)
--   admin@biblioteca.com       / senha: admin123
--   voluntario@biblioteca.com  / senha: voluntario123
-- ------------------------------------------------------------
INSERT INTO usuario (nome, email, senha) VALUES
('Administrador', 'admin@biblioteca.com', '65536:kaDNahqWHN1EPfpxK1r/dQ==:4Bnn/xmV4nd3+msDh6cJIo58ENCcByzdrygxTcS7vwI='),
('Voluntário Teste', 'voluntario@biblioteca.com', '65536:O16k+ijRYX7de/SYMtXD9Q==:KfqlgZ54IW1nC6LL2FhyEnKHl+mv60VgGM/ewWTN6g4=');

-- ------------------------------------------------------------
-- Livros para teste
-- ------------------------------------------------------------
INSERT INTO livro (titulo, autor, editora, ano_publicacao, isbn, quantidade) VALUES
('Dom Casmurro', 'Machado de Assis', 'Principis', 1899, '9786555524253', 5),
('Memórias Póstumas de Brás Cubas', 'Machado de Assis', 'Principis', 1881, '9786555523911', 3),
('Capitães da Areia', 'Jorge Amado', 'Companhia das Letras', 1937, '9788535914061', 4),
('Vidas Secas', 'Graciliano Ramos', 'Record', 1938, '9788501016270', 6),
('O Cortiço', 'Aluísio Azevedo', 'Ática', 1890, '9788508132324', 2),
('Clean Code', 'Robert C. Martin', 'Alta Books', 2009, '9788576082675', 3),
('Design Patterns', 'Erich Gamma', 'Bookman', 1994, '9788573076103', 2),
('Java: Como Programar', 'Paul Deitel', 'Pearson', 2017, '9788543004792', 4);
