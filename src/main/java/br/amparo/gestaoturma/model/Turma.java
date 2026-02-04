package br.amparo.gestaoturma.model;

/**
 * Record que representa uma Turma no sistema de Gestão de Turma
 * Cada turma pode conter múltiplos alunos
 */
public record Turma(
    int id,
    String nome,
    String serie,
    String turno,
    String ano
) {
    /**
     * Construtor secundário para criar uma nova turma (sem ID)
     */
    public Turma(String nome, String serie, String turno, String ano) {
        this(0, nome, serie, turno, ano);
    }
    
    /**
     * Validação básica da turma
     */
    public boolean isValida() {
        return nome != null && !nome.isBlank() &&
               serie != null && !serie.isBlank() &&
               turno != null && !turno.isBlank() &&
               ano != null && !ano.isBlank();
    }
    
    /**
     * Retorna a descrição completa da turma
     */
    public String getDescricao() {
        return String.format("%s - %s (%s) - %s", nome, serie, turno, ano);
    }
}
