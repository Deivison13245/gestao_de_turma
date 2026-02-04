package br.amparo.gestaoturma.dao;

import br.amparo.gestaoturma.model.Aluno;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Data Access Object para gerenciar alunos no banco SQLite
 */
public class AlunoDAO {
    private static final String DB_URL = "jdbc:sqlite:alunos.db";
    private static final String BACKUP_DIR = "backup";
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Erro ao carregar driver SQLite: " + e.getMessage());
        }
    }
    
    public AlunoDAO() {
        inicializarBancoDados();
        criarDiretorioBackup();
    }
    
    /**
     * Inicializa o banco de dados com a tabela de alunos
     */
    private void inicializarBancoDados() {
        String sql = "CREATE TABLE IF NOT EXISTS aluno (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                     "nome TEXT NOT NULL," +
                     "idade INTEGER NOT NULL," +
                     "nota REAL NOT NULL CHECK(nota >= 0 AND nota <= 10)," +
                     "turma_id INTEGER DEFAULT 0," +
                     "email_aluno TEXT DEFAULT ''," +
                     "criado_em DATETIME DEFAULT CURRENT_TIMESTAMP)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            stmt.setQueryTimeout(5);
            
            // Verifica e adiciona colunas se não existirem
            try {
                stmt.executeQuery("SELECT turma_id FROM aluno LIMIT 1");
            } catch (SQLException e) {
                try {
                    stmt.execute("ALTER TABLE aluno ADD COLUMN turma_id INTEGER DEFAULT 0");
                } catch (SQLException ex) {
                    // Coluna já existe
                }
            }
            
            // Verifica se a coluna email_aluno existe, se não adiciona
            try {
                stmt.executeQuery("SELECT email_aluno FROM aluno LIMIT 1");
            } catch (SQLException e) {
                try {
                    stmt.execute("ALTER TABLE aluno ADD COLUMN email_aluno TEXT DEFAULT ''");
                } catch (SQLException ex) {
                    // Coluna já existe
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao inicializar banco: " + e.getMessage());
        }
    }
    
    /**
     * Cria diretório para backups
     */
    private void criarDiretorioBackup() {
        try {
            Files.createDirectories(Paths.get(BACKUP_DIR));
        } catch (Exception e) {
            System.err.println("Erro ao criar diretório de backup: " + e.getMessage());
        }
    }
    
    /**
     * Insere um novo aluno
     */
    public void criar(Aluno aluno) {
        if (!aluno.isNotaValida()) {
            throw new IllegalArgumentException("Nota deve estar entre 0 e 10");
        }
        
        String sql = "INSERT INTO aluno(nome, idade, nota, turma_id, email_aluno) VALUES(?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, aluno.nome());
            pstmt.setInt(2, aluno.idade());
            pstmt.setDouble(3, aluno.nota());
            pstmt.setInt(4, aluno.turmaId());
            pstmt.setString(5, aluno.emailAluno());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao criar aluno: " + e.getMessage());
        }
    }
    
    /**
     * Lê um aluno por ID
     */
    public Aluno lerPorId(int id) {
        String sql = "SELECT * FROM aluno WHERE id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Aluno(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getInt("idade"),
                    rs.getDouble("nota"),
                    rs.getInt("turma_id"),
                    rs.getString("email_aluno")
                );
            }
        } catch (SQLException e) {
            System.err.println("Erro ao ler aluno por ID: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Lê todos os alunos
     */
    public List<Aluno> lerTodos() {
        List<Aluno> alunos = new ArrayList<>();
        String sql = "SELECT * FROM aluno ORDER BY nome";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                alunos.add(new Aluno(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getInt("idade"),
                    rs.getDouble("nota"),
                    rs.getInt("turma_id"),
                    rs.getString("email_aluno")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao ler todos os alunos: " + e.getMessage());
        }
        return alunos;
    }
    
    /**
     * Atualiza os dados de um aluno
     */
    public void atualizar(Aluno aluno) {
        if (!aluno.isNotaValida()) {
            throw new IllegalArgumentException("Nota deve estar entre 0 e 10");
        }
        
        String sql = "UPDATE aluno SET nome = ?, idade = ?, nota = ?, turma_id = ?, email_aluno = ? WHERE id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, aluno.nome());
            pstmt.setInt(2, aluno.idade());
            pstmt.setDouble(3, aluno.nota());
            pstmt.setInt(4, aluno.turmaId());
            pstmt.setString(5, aluno.emailAluno());
            pstmt.setInt(6, aluno.id());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar aluno: " + e.getMessage());
        }
    }
    
    /**
     * Deleta um aluno
     */
    public void deletar(int id) {
        String sql = "DELETE FROM aluno WHERE id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao deletar aluno: " + e.getMessage());
        }
    }
    
    /**
     * Lê alunos de uma turma específica
     */
    public List<Aluno> lerPorTurma(int turmaId) {
        List<Aluno> alunos = new ArrayList<>();
        String sql = "SELECT * FROM aluno WHERE turma_id = ? ORDER BY nome";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, turmaId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                alunos.add(new Aluno(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getInt("idade"),
                    rs.getDouble("nota"),
                    rs.getInt("turma_id"),
                    rs.getString("email_aluno")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao ler alunos por turma: " + e.getMessage());
        }
        return alunos;
    }
    
    /**
     * Conta quantos alunos existem em uma turma
     */
    public int contarPorTurma(int turmaId) {
        String sql = "SELECT COUNT(*) as total FROM aluno WHERE turma_id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, turmaId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao contar alunos por turma: " + e.getMessage());
        }
        return 0;
    }
    
    /**     * Lê alunos por email do aluno
     */
    public List<Aluno> lerPorEmailAluno(String emailAluno) {
        List<Aluno> alunos = new ArrayList<>();
        String sql = "SELECT * FROM aluno WHERE email_aluno = ? AND email_aluno != '' ORDER BY nome";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, emailAluno);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                alunos.add(new Aluno(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getInt("idade"),
                    rs.getDouble("nota"),
                    rs.getInt("turma_id"),
                    rs.getString("email_aluno")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao ler alunos por email: " + e.getMessage());
        }
        return alunos;
    }
    
    /**     * Realiza backup automático do banco de dados
     */
    public void fazerBackup() {
        try {
            String timestamp = String.valueOf(System.currentTimeMillis());
            String backupPath = BACKUP_DIR + "/alunos_backup_" + timestamp + ".db";
            Files.copy(
                Paths.get("alunos.db"),
                Paths.get(backupPath)
            );
            System.out.println("Backup realizado: " + backupPath);
        } catch (Exception e) {
            System.err.println("Erro ao fazer backup: " + e.getMessage());
        }
    }
}
