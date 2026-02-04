-- Script de inicialização do banco de dados SQLite
-- Gestão de Turma - Sala de Aula Digital

CREATE TABLE IF NOT EXISTS aluno (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    idade INTEGER NOT NULL,
    nota REAL NOT NULL CHECK(nota >= 0 AND nota <= 10),
    criado_em DATETIME DEFAULT CURRENT_TIMESTAMP
);
