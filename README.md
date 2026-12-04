# Sistema de Gerenciamento de Biblioteca

## Sobre o projeto

Durante o curso **Java Completo: Programação Orientada a Objetos + Projetos**, do professor Nélio Alves, tive a oportunidade de estudar e aprofundar meus conhecimentos na linguagem Java, principalmente em conceitos relacionados à Programação Orientada a Objetos (POO).

Ao longo do curso, um dos conteúdos estudados foi a integração do Java com o banco de dados MySQL. A partir desse aprendizado, surgiu o interesse em desenvolver um projeto próprio para praticar essa integração e aplicar os conceitos estudados.

A proposta consiste em um sistema simples de gerenciamento de biblioteca, organizado em três tabelas principais:

- **books:** armazena as informações dos livros.
- **readers:** armazena as informações dos leitores.
- **loans:** armazena os registros de empréstimos.

A aplicação Java é responsável por receber e validar as informações, armazená-las em objetos e aplicar as regras de negócio por meio da camada de serviços. Após as validações, as operações de persistência são realizadas utilizando JDBC, responsável pela comunicação com o MySQL.

## Funcionalidades

O sistema possui as seguintes funcionalidades:

### Gerenciamento de livros
- Cadastro de livros com informações como título, autor, ISBN, categoria e quantidade de exemplares.
- Consulta de livros cadastrados.
- Ativação e desativação de livros.
- Controle da quantidade de cópias disponíveis para empréstimo.

### Gerenciamento de leitores
- Cadastro de leitores com informações pessoais e de contato.
- Consulta de leitores cadastrados.
- Ativação e desativação de leitores.
- Preservação do histórico de empréstimos, mesmo após a desativação de um leitor.

### Gerenciamento de empréstimos
- Registro de empréstimos vinculados a livros e leitores.
- Consulta de empréstimos cadastrados.
- Busca de empréstimos por ID.
- Renovação da data de vencimento.
- Registro de devoluções.
- Identificação automática da situação do empréstimo: ativo, atrasado ou devolvido.

### Regras de negócio e validações
- Impedir empréstimos para leitores ou livros inativos.
- Impedir empréstimos quando não existem cópias disponíveis.
- Atualizar a quantidade de exemplares disponíveis após empréstimos e devoluções.
- Impedir devoluções duplicadas.
- Validar as condições para renovação de empréstimos.
- Utilizar transações para manter a consistência dos dados durante operações de empréstimo e devolução.
## Estrutura do projeto

```text
GerenciamentoBiblioteca/
│
├── src/
│   ├── application/
│   ├── db/
│   └── model/
│       ├── dao/
│       │   └── impl/
│       ├── entities/
│       └── services/
│
├── .gitignore
├── db.properties
└── README.md
```

### Organização dos pacotes e arquivos

- **src/:** contém o código-fonte da aplicação, organizado em pacotes.
- **application/:** contém a classe principal e a lógica de interação com o usuário.
- **db/:** contém as classes responsáveis pelo gerenciamento da conexão com o banco de dados e pelo tratamento de exceções relacionadas ao banco.
- **model/dao/:** contém as interfaces que definem as operações de acesso aos dados.
- **model/dao/impl/:** contém as implementações das interfaces DAO utilizando JDBC.
- **model/entities/:** contém as classes que representam as entidades do sistema.
- **model/services/:** contém as classes responsáveis pelas regras de negócio e validações de cada entidade.
- **.gitignore:** define os arquivos e diretórios que não devem ser versionados pelo Git.
- **db.properties:** arquivo de configuração com as informações necessárias para a conexão com o banco de dados.

## Tecnologias e ferramentas utilizadas

- **Java:** versão 25.
- **JDBC:** integração e comunicação entre Java e MySQL.
- **MySQL:** sistema gerenciador de banco de dados.
- **IntelliJ IDEA:** ambiente de desenvolvimento utilizado.

## Estrutura do banco de dados

Tabela Books
```
CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    category VARCHAR(50) NOT NULL,
    publication_year INT NOT NULL,
    total_copies INT NOT NULL DEFAULT 0,
    available_copies INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE
);
```

Tabela Readers
```
CREATE TABLE readers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    registration_date DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);
```

Tabela Loans
```
CREATE TABLE loans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reader_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    loan_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,

    CONSTRAINT fk_loan_reader
        FOREIGN KEY (reader_id)
        REFERENCES readers(id),

    CONSTRAINT fk_loan_book
        FOREIGN KEY (book_id)
        REFERENCES books(id)
);
```