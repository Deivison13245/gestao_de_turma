package br.amparo.gestaoturma.service;

import br.amparo.gestaoturma.dao.UsuarioDAO;
import br.amparo.gestaoturma.model.Usuario;
import br.amparo.gestaoturma.model.TipoUsuario;
import java.util.Optional;

/**
 * Serviço de autenticação para diferentes tipos de usuários
 */
public class AutenticacaoService {
    
    private final UsuarioDAO usuarioDAO;
    private Usuario usuarioLogado;
    
    public AutenticacaoService() {
        this.usuarioDAO = new UsuarioDAO();
    }
    
    /**
     * Autentica usuário com email e senha
     */
    public boolean autenticar(String email, String senha) {
        Optional<Usuario> usuario = usuarioDAO.autenticar(email, senha);
        
        if (usuario.isPresent()) {
            this.usuarioLogado = usuario.get();
            return true;
        }
        return false;
    }
    
    /**
     * Retorna usuário atualmente logado
     */
    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }
    
    /**
     * Verifica se há usuário logado
     */
    public boolean estaAutenticado() {
        return usuarioLogado != null;
    }
    
    /**
     * Faz logout do usuário
     */
    public void logout() {
        usuarioLogado = null;
    }
    
    /**
     * Retorna informações de login para demonstração
     */
    public static String getInfoCredenciais() {
        return """
            CREDENCIAIS PADRÃO DO SISTEMA:
            
            👨‍🏫 PROFESSOR:
            Email: professor@escola.com
            Senha: prof123
            Permissões: Editar alunos, Ver relatórios, Exportar dados
            
            👨‍🎓 ALUNO:
            Email: aluno@escola.com
            Senha: aluno123
            Permissões: Visualizar informações apenas (leitura)
            
            👔 COORDENADOR:
            Email: coordenador@escola.com
            Senha: coord123
            Permissões: TODAS - Editar alunos, Gerenciar turmas, Relatórios, Exportar
            """;
    }
}
