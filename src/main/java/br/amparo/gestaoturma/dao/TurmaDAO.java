package br.amparo.gestaoturma.dao;

import br.amparo.gestaoturma.model.Turma;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para gerenciar turmas no banco SQLite
 */
public class TurmaDAO {
    private static final String DB_URL = "jdbc:sqlite:alunos.db";
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Erro ao carregar driver SQLite: " + e.getMessage());
        }
    }
    
    public TurmaDAO() {
        inicializarBancoDados();
    }
    
    /**
     * Inicializa o banco de dados com a tabela de turmas
     */
    private void inicializarBancoDados() {
        String sqlTurma = "CREATE TABLE IF NOT EXISTS turma (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         "nome TEXT NOT NULL," +
                         "serie TEXT NOT NULL," +
                         "turno TEXT NOT NULL," +
                         "ano TEXT NOT NULL," +
                         "criado_em DATETIME DEFAULT CURRENT_TIMESTAMP)";
        
        // Adiciona coluna turma_id à tabela aluno se não existir
        String sqlAlterAluno = "PRAGMA table_info(aluno)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlTurma);
            
            // Verifica se coluna turma_id existe
            ResultSet rs = stmt.executeQuery(sqlAlterAluno);
            boolean temTurmaId = false;
            while (rs.next()) {
                if ("turma_id".equals(rs.getString("name"))) {
                    temTurmaId = true;
                    break;
                }
            }
            
            // Se não existir, adiciona a coluna
            if (!temTurmaId) {
                stmt.execute("ALTER TABLE aluno ADD COLUMN turma_id INTEGER DEFAULT 0");
                System.out.println("✓ Coluna 'turma_id' adicionada à tabela 'aluno'");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao inicializar banco: " + e.getMessage());
        }
    }
    
    /**
     * Insere uma nova turma
     */
    public int criar(Turma turma) {
        if (!turma.isValida()) {
            throw new IllegalArgumentException("Turma inválida");
        }
        
        String sql = "INSERT INTO turma(nome, serie, turno, ano) VALUES(?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, turma.nome());
            pstmt.setString(2, turma.serie());
            pstmt.setString(3, turma.turno());
            pstmt.setString(4, turma.ano());
            
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao criar turma: " + e.getMessage());
        }
        return -1;
    }
    
    /**
     * Lê uma turma por ID
     */
    public Turma lerPorId(int id) {
        String sql = "SELECT * FROM turma WHERE id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Turma(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("serie"),
                    rs.getString("turno"),
                    rs.getString("ano")
                );
            }
        } catch (SQLException e) {
            System.err.println("Erro ao ler turma: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Lê todas as turmas
     */
    public List<Turma> lerTodas() {
        List<Turma> turmas = new ArrayList<>();
        String sql = "SELECT * FROM turma ORDER BY nome, serie";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                turmas.add(new Turma(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("serie"),
                    rs.getString("turno"),
                    rs.getString("ano")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao ler turmas: " + e.getMessage());
        }
        return turmas;
    }
    
    /**
     * Atualiza uma turma
     */
    public void atualizar(Turma turma) {
        if (!turma.isValida()) {
            throw new IllegalArgumentException("Turma inválida");
        }
        
        String sql = "UPDATE turma SET nome = ?, serie = ?, turno = ?, ano = ? WHERE id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, turma.nome());
            pstmt.setString(2, turma.serie());
            pstmt.setString(3, turma.turno());
            pstmt.setString(4, turma.ano());
            pstmt.setInt(5, turma.id());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar turma: " + e.getMessage());
        }
    }
    
    /**
     * Deleta uma turma (e seus alunos associados)
     */
    public void deletar(int id) {
        String sql = "DELETE FROM turma WHERE id = ?";
        String sqlAlunos = "DELETE FROM aluno WHERE turma_id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt1 = conn.prepareStatement(sqlAlunos);
             PreparedStatement pstmt2 = conn.prepareStatement(sql)) {
            
            // Primeiro deleta os alunos
            pstmt1.setInt(1, id);
            pstmt1.executeUpdate();
            
            // Depois deleta a turma
            pstmt2.setInt(1, id);
            pstmt2.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao deletar turma: " + e.getMessage());
        }
    }
    
    /**
     * Conta quantas turmas existem
     */
    public int contar() {
        String sql = "SELECT COUNT(*) as total FROM turma";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao contar turmas: " + e.getMessage());
        }
        return 0;
    }
}
