# 📚 Gestão de Turma - Sistema Escolar

## 🎯 Início Rápido

### Primeiro Uso? 
Execute em ordem:
1. `INSTALACAO.bat` - Configura o ambiente (apenas uma vez)
2. `INICIAR.bat` - Inicia a aplicação

### Credenciais Padrão
- **Professor:** prof / prof123
- **Aluno:** aluno / aluno123  
- **Coordenador:** coord / coord123

---

## 📖 Documentação

| Arquivo | Descrição | Quando ler |
|---------|-----------|-----------|
| **GUIA_CLIENTE.md** | Manual do usuário | 👈 **COMECE AQUI** |
| **INICIO_RAPIDO.md** | Começar em 3 minutos | Apressado? |
| **MANUAL_COMPLETO.md** | Documentação detalhada | Análise profunda |

---

## 🚀 Como Executar

### Opção 1: Via Maven (Desenvolvimento)
```bash
INICIAR.bat
```

### Opção 2: JAR Compilado (Produção)
```bash
mvn clean package -DskipTests
EXECUTAR_JAR.bat
```

---

## 💻 Configuração Técnica

```
gestao_de_turma/
├── src/
│   └── main/
│       ├── java/br/amparo/gestaoturma/
│       │   ├── Main.java                (Entrada)
│       │   ├── dao/                     (Acesso dados)
│       │   ├── model/                   (Estruturas)
│       │   ├── service/                 (Lógica)
│       │   └── view/                    (Interface)
│       └── resources/
│           └── database.sql             (Schema)
├── target/
│   └── *.jar                            (Executável)
└── pom.xml                              (Maven config)
│       │   │   └── RelatorioExportService.java (Exportação)
│       │   └── view/
│       │       ├── AppPrincipal.java     (Tela principal)
│       │       └── LoginView.java        (Tela de login)
│       └── resources/
│           └── database.sql         (Schema SQLite)
├── target/                          ← Compilados (ignore)
├── backup/                          ← Backups de dados
└── alunos.db                        ← Banco de dados
```

---

## 🔐 Credenciais Padrão

```
👨‍🏫 Professor
Email: professor@escola.com
Senha: prof123

👨‍🎓 Aluno
Email: aluno@escola.com
Senha: aluno123

👔 Coordenação
Email: coordenador@escola.com
Senha: coord123
```

---

## 📞 Próximos Passos

1. Instale Java 21
2. Abra terminal na pasta do projeto
3. Execute: `mvn clean javafx:run`
4. Faça login com uma das credenciais acima
5. Comece a usar!

---

## 📚 Informações Técnicas

| Aspecto | Detalhe |
|--------|---------|
| **Linguagem** | Java 21 (LTS) |
| **UI Framework** | JavaFX 21.0.1 |
| **Banco de Dados** | SQLite 3.44 |
| **Build Tool** | Maven 3.9+ |
| **Padrão Arquitetural** | DAO + Service + View |
| **Autenticação** | 3 níveis com permissões |
| **Funcionalidades** | CRUD + Estatísticas + Exportação + Backup |

---

## ✅ Features Implementadas

- ✅ Sistema de autenticação com 3 níveis de acesso
- ✅ Interface JavaFX com design moderno (cores, emojis)
- ✅ Cadastro, edição e exclusão de alunos
- ✅ Cálculo automático de estatísticas
- ✅ Exportação em TXT e CSV
- ✅ Backup automático de dados
- ✅ Controle de permissões por perfil
- ✅ Modo leitura para alunos
- ✅ Documentação completa

---

## 🚀 Versão Atual

**v1.1.0** - 02 de Fevereiro de 2026

✨ Novo: Sistema de autenticação com 3 perfis  
✨ Novo: Design visual melhorado  
✨ Novo: Manual consolidado em português claro

---

**Desenvolvido com ❤️ para Educação Digital**

Java 21 | JavaFX 21 | SQLite | Maven
