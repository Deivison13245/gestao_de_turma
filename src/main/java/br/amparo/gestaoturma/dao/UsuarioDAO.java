package br.amparo.gestaoturma.dao;

import br.amparo.gestaoturma.model.Usuario;
import br.amparo.gestaoturma.model.TipoUsuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para gerenciar usuários no banco SQLite
 */
public class UsuarioDAO {
    private static final String DB_URL = "jdbc:sqlite:alunos.db";
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Erro ao carregar driver SQLite: " + e.getMessage());
        }
    }
    
    public UsuarioDAO() {
        inicializarBancoDados();
    }
    
    /**
     * Inicializa o banco de dados com a tabela de usuários
     */
    private void inicializarBancoDados() {
        String sql = "CREATE TABLE IF NOT EXISTS usuario (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                     "nome TEXT NOT NULL," +
                     "email TEXT NOT NULL UNIQUE," +
                     "senha TEXT NOT NULL," +
                     "tipo TEXT NOT NULL," +
                     "criado_em DATETIME DEFAULT CURRENT_TIMESTAMP)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            stmt.setQueryTimeout(5);
            
            // Verifica se há dados padrão e insere se não houver
            try {
                String checkSql = "SELECT COUNT(*) FROM usuario";
                ResultSet rs = stmt.executeQuery(checkSql);
                if (rs.next() && rs.getInt(1) == 0) {
                    inserirUsuariosPadroes();
                }
            } catch (SQLException e) {
                // Tabela vazia ou erro de acesso, tenta inserir padrões
                try {
                    inserirUsuariosPadroes();
                } catch (Exception ex) {
                    System.err.println("Aviso: Não foi possível inserir usuários padrões: " + ex.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao inicializar banco de usuários: " + e.getMessage());
        }
    }
    
    /**
     * Insere usuários padrão do sistema na primeira inicialização
     */
    private void inserirUsuariosPadroes() {
        String sql = "INSERT INTO usuario(nome, email, senha, tipo) VALUES(?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // Configura timeout para evitar travamento
            conn.setNetworkTimeout(null, 5000);
            
            // Professor padrão
            pstmt.setString(1, "Prof. João Silva");
            pstmt.setString(2, "professor@escola.com");
            pstmt.setString(3, "prof123");
            pstmt.setString(4, TipoUsuario.PROFESSOR.name());
            pstmt.addBatch();
            
            // Aluno padrão
            pstmt.setString(1, "João Aluno");
            pstmt.setString(2, "aluno@escola.com");
            pstmt.setString(3, "aluno123");
            pstmt.setString(4, TipoUsuario.ALUNO.name());
            pstmt.addBatch();
            
            // Coordenador padrão
            pstmt.setString(1, "Coordenador Pedro");
            pstmt.setString(2, "coordenador@escola.com");
            pstmt.setString(3, "coord123");
            pstmt.setString(4, TipoUsuario.COORDENACAO.name());
            pstmt.addBatch();
            
            pstmt.executeBatch();
        } catch (SQLException e) {
            // Se falhar por causa de email duplicado, significa que os usuários já existem
            if (e.getMessage().contains("UNIQUE constraint") || e.getMessage().contains("database is locked")) {
                // Silenciosamente ignora - usuários já existem
            } else {
                System.err.println("Aviso ao inserir usuários padrões: " + e.getMessage());
            }
        }
    }
    
    /**
     * Cria um novo usuário
     */
    public void criar(Usuario usuario) {
        String sql = "INSERT INTO usuario(nome, email, senha, tipo) VALUES(?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usuario.nome());
            pstmt.setString(2, usuario.email());
            pstmt.setString(3, usuario.senha());
            pstmt.setString(4, usuario.tipo().name());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao criar usuário: " + e.getMessage());
            throw new RuntimeException("Erro ao criar usuário: " + e.getMessage());
        }
    }
    
    /**
     * Busca usuário por email e senha
     */
    public Optional<Usuario> autenticar(String email, String senha) {
        String sql = "SELECT * FROM usuario WHERE email = ? AND senha = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, senha);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(new Usuario(
                    rs.getString("nome"),
                    rs.getString("email"),
                    rs.getString("senha"),
                    TipoUsuario.valueOf(rs.getString("tipo"))
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao autenticar usuário: " + e.getMessage());
        }
        return Optional.empty();
    }
    
    /**
     * Busca usuário por email
     */
    public Optional<Usuario> buscarPorEmail(String email) {
        String sql = "SELECT * FROM usuario WHERE email = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(new Usuario(
                    rs.getString("nome"),
                    rs.getString("email"),
                    rs.getString("senha"),
                    TipoUsuario.valueOf(rs.getString("tipo"))
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuário por email: " + e.getMessage());
        }
        return Optional.empty();
    }
    
    /**
     * Lista todos os usuários
     */
    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuario ORDER BY nome";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                usuarios.add(new Usuario(
                    rs.getString("nome"),
                    rs.getString("email"),
                    rs.getString("senha"),
                    TipoUsuario.valueOf(rs.getString("tipo"))
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar usuários: " + e.getMessage());
        }
        return usuarios;
    }
    
    /**
     * Lista usuários por tipo
     */
    public List<Usuario> listarPorTipo(TipoUsuario tipo) {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuario WHERE tipo = ? ORDER BY nome";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tipo.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                usuarios.add(new Usuario(
                    rs.getString("nome"),
                    rs.getString("email"),
                    rs.getString("senha"),
                    TipoUsuario.valueOf(rs.getString("tipo"))
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar usuários por tipo: " + e.getMessage());
        }
        return usuarios;
    }
    
    /**
     * Verifica se email já existe
     */
    public boolean emailExiste(String email) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE email = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar email: " + e.getMessage());
        }
        return false;
    }
}
