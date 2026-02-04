package br.amparo.gestaoturma.model;

/**
 * Enum que define os diferentes níveis de acesso na aplicação
 */
public enum TipoUsuario {
    ALUNO("Aluno", "Visualiza apenas suas notas"),
    PROFESSOR("Professor", "Gerencia alunos e notas da turma"),
    COORDENACAO("Coordenação", "Acesso total e relatórios gerenciais");
    
    private final String descricao;
    private final String permissao;
    
    TipoUsuario(String descricao, String permissao) {
        this.descricao = descricao;
        this.permissao = permissao;
    }
    
    public String getDescricao() {
        return descricao;
    }
    
    public String getPermissao() {
        return permissao;
    }
}
