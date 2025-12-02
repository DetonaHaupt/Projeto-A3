Aqui está o conteúdo completo e formatado para o seu arquivo README.md.

Este documento atende exatamente ao critério de avaliação que exige uma descrição do projeto e o passo a passo de configuração e execução.

Copie o texto abaixo e salve em um arquivo chamado README.md.

Sistema de Gerenciamento de Academia - Projeto A3
1. Descrição do Projeto
Este projeto consiste em um sistema desenvolvido em Java com interface gráfica Swing para o gerenciamento de uma academia. O objetivo é permitir o cadastro, consulta e exclusão de alunos e o gerenciamento de seus respectivos treinos, persistindo os dados em um banco de dados relacional (SQL Server).

O sistema foi projetado com uma arquitetura simples baseada em DAO (Data Access Object) para separar a lógica de banco de dados da interface visual, facilitando a manutenção e organização do código.

Funcionalidades
Gestão de Alunos: Cadastro completo (Nome, CPF, Nascimento, Telefone, Email), listagem e exclusão.

Gestão de Treinos: Cadastro de treinos vinculados a um aluno e visualização do histórico.

Interface Gráfica: Tela inicial de boas-vindas e tela principal maximizada com abas para navegação.

2. Tecnologias Utilizadas
Linguagem: Java (JDK 8 ou superior).

Interface: Java Swing (Biblioteca padrão).

Banco de Dados: SQL Server.

Driver de Conexão: Microsoft JDBC Driver for SQL Server (mssql-jdbc).

3. Passo a Passo de Configuração e Execução
Pré-requisitos
Certifique-se de ter instalado em sua máquina:

Java JDK.

SQL Server (Local ou Remoto).

IDE Java (VS Code, Eclipse, IntelliJ ou NetBeans).

Arquivo do driver mssql-jdbc.jar.

Passo 1: Criação do Banco de Dados
Execute o script abaixo no seu gerenciador de banco de dados (ex: SQL Server Management Studio) para criar a estrutura necessária:

SQL

CREATE DATABASE academia;
GO

USE academia;
GO

-- Tabela de Alunos
CREATE TABLE alunos (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) NOT NULL,
    data_nascimento VARCHAR(20),
    telefone VARCHAR(20),
    email VARCHAR(100)
);
GO

-- Tabela de Treinos
CREATE TABLE treinos (
    id INT IDENTITY(1,1) PRIMARY KEY,
    aluno_id INT NOT NULL,
    tipo_treino VARCHAR(50),
    descricao VARCHAR(MAX),
    duracao_minutos INT,
    data_inicio VARCHAR(20),
    FOREIGN KEY (aluno_id) REFERENCES alunos(id) ON DELETE CASCADE
);
GO
Passo 2: Configuração do Projeto
Abra o projeto na sua IDE.

Adicione o arquivo mssql-jdbc.jar às bibliotecas do projeto (Build Path / Referenced Libraries).

Abra o arquivo SistemaFinal.java.

Localize a classe ConexaoSimples e atualize a linha de conexão com seu usuário e senha do SQL Server:

Java

// Exemplo:
return DriverManager.getConnection(url, "sa", "SUA_SENHA_AQUI");
Passo 3: Execução
Compile o arquivo SistemaFinal.java.

Execute a classe principal.

O sistema abrirá a Tela Inicial.

Clique em "INICIAR SISTEMA" para acessar as funcionalidades.

4. Autores
Guilherme Haupt

Mateus Leoni

Daniel Garcia

Data: 02/12/2025.