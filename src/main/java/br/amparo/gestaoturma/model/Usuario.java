package br.amparo.gestaoturma.model;

/**
 * Record que representa um Usuário do sistema com diferentes níveis de acesso
 */
public record Usuario(
    String nome,
    String email,
    String senha,
    TipoUsuario tipo
) {
    /**
     * Valida credenciais do usuário
     */
    public boolean validarSenha(String senhaDigitada) {
        // Em produção, usar hash como BCrypt
        // Aqui é simplificado para demonstração
        return this.senha.equals(senhaDigitada);
    }
    
    /**
     * Verifica se usuário é professor
     */
    public boolean isProfessor() {
        return tipo == TipoUsuario.PROFESSOR;
    }
    
    /**
     * Verifica se usuário é aluno
     */
    public boolean isAluno() {
        return tipo == TipoUsuario.ALUNO;
    }
    
    /**
     * Verifica se usuário é coordenação
     */
    public boolean isCoordenacao() {
        return tipo == TipoUsuario.COORDENACAO;
    }
    
    /**
     * Verifica se tem permissão de editar
     */
    public boolean temPermissaoEditar() {
        return isProfessor() || isCoordenacao();
    }
    
    /**
     * Verifica se tem permissão de visualizar relatórios
     */
    public boolean temPermissaoRelatorios() {
        return isProfessor() || isCoordenacao();
    }
    
    /**
     * Verifica se tem permissão de gerenciar turmas (apenas coordenador)
     */
    public boolean temPermissaoGerenciarTurmas() {
        return isCoordenacao();
    }
    
    /**
     * Verifica se tem permissão de fazer backup
     */
    public boolean temPermissaoBackup() {
        return isCoordenacao();
    }
}
