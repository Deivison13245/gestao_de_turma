package br.amparo.gestaoturma.model;

/**
 * Record que representa um Aluno no sistema de Gestão de Turma
 * Contém informações básicas, nota de avaliação e turma
 */
public record Aluno(
    int id,
    String nome,
    int idade,
    double nota,
    int turmaId,
    String emailAluno
) {
    /**
     * Construtor secundário para criar um novo aluno (sem ID)
     */
    public Aluno(String nome, int idade, double nota, int turmaId) {
        this(0, nome, idade, nota, turmaId, "");
    }
    
    /**
     * Construtor para criar aluno com email
     */
    public Aluno(String nome, int idade, double nota, int turmaId, String emailAluno) {
        this(0, nome, idade, nota, turmaId, emailAluno);
    }
    
    /**
     * Construtor para compatibilidade com dados antigos (sem turmaId)
     */
    public Aluno(int id, String nome, int idade, double nota) {
        this(id, nome, idade, nota, 0, "");
    }
    
    /**
     * Construtor para criar aluno sem turma atribuída
     */
    public Aluno(String nome, int idade, double nota) {
        this(0, nome, idade, nota, 0, "");
    }
    
    /**
     * Valida se a nota está no intervalo 0-10
     */
    public boolean isNotaValida() {
        return nota >= 0 && nota <= 10;
    }
    
    /**
     * Verifica se o aluno foi aprovado (nota >= 6.0)
     */
    public boolean isAprovado() {
        return nota >= 6.0;
    }
    
    /**
     * Retorna a faixa de desempenho do aluno
     */
    public String getFaixaDesempenho() {
        if (nota >= 9.0) return "Excelente";
        if (nota >= 7.0) return "Bom";
        if (nota >= 6.0) return "Satisfatório";
        return "Insuficiente";
    }
}
