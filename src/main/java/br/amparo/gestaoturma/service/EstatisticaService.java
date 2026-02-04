package br.amparo.gestaoturma.service;

import br.amparo.gestaoturma.dao.AlunoDAO;
import br.amparo.gestaoturma.model.Aluno;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Serviço para calcular estatísticas e gerar relatórios sobre os alunos
 */
public class EstatisticaService {
    private final AlunoDAO alunoDAO;
    
    public EstatisticaService(AlunoDAO alunoDAO) {
        this.alunoDAO = alunoDAO;
    }
    
    /**
     * Retorna o total de alunos cadastrados
     */
    public int getTotalAlunos() {
        return alunoDAO.lerTodos().size();
    }
    
    /**
     * Calcula a média geral de notas da turma
     */
    public double getMediaGeral() {
        List<Aluno> alunos = alunoDAO.lerTodos();
        if (alunos.isEmpty()) return 0.0;
        
        return alunos.stream()
            .mapToDouble(Aluno::nota)
            .average()
            .orElse(0.0);
    }
    
    /**
     * Retorna a maior nota da turma
     */
    public double getMaiorNota() {
        return alunoDAO.lerTodos().stream()
            .mapToDouble(Aluno::nota)
            .max()
            .orElse(0.0);
    }
    
    /**
     * Retorna a menor nota da turma
     */
    public double getMenorNota() {
        return alunoDAO.lerTodos().stream()
            .mapToDouble(Aluno::nota)
            .min()
            .orElse(0.0);
    }
    
    /**
     * Retorna a quantidade de alunos aprovados (nota >= 6.0)
     */
    public long getAlunosAprovados() {
        return alunoDAO.lerTodos().stream()
            .filter(Aluno::isAprovado)
            .count();
    }
    
    /**
     * Retorna a quantidade de alunos reprovados (nota < 6.0)
     */
    public long getAlunosReprovados() {
        return alunoDAO.lerTodos().stream()
            .filter(a -> !a.isAprovado())
            .count();
    }
    
    /**
     * Calcula a porcentagem de aprovação
     */
    public double getPorcentagemAprovacao() {
        int total = getTotalAlunos();
        if (total == 0) return 0.0;
        
        return (getAlunosAprovados() * 100.0) / total;
    }
    
    // ===== MÉTODOS COM LISTA FILTRADA =====
    
    /**
     * Calcula a média geral de notas de uma lista específica de alunos
     */
    public double getMediaGeral(List<Aluno> alunos) {
        if (alunos.isEmpty()) return 0.0;
        
        return alunos.stream()
            .mapToDouble(Aluno::nota)
            .average()
            .orElse(0.0);
    }
    
    /**
     * Retorna a maior nota de uma lista específica de alunos
     */
    public double getMaiorNota(List<Aluno> alunos) {
        return alunos.stream()
            .mapToDouble(Aluno::nota)
            .max()
            .orElse(0.0);
    }
    
    /**
     * Retorna a menor nota de uma lista específica de alunos
     */
    public double getMenorNota(List<Aluno> alunos) {
        return alunos.stream()
            .mapToDouble(Aluno::nota)
            .min()
            .orElse(0.0);
    }
    
    /**
     * Retorna a quantidade de alunos aprovados de uma lista específica
     */
    public long getAlunosAprovados(List<Aluno> alunos) {
        return alunos.stream()
            .filter(Aluno::isAprovado)
            .count();
    }
    
    /**
     * Retorna a quantidade de alunos reprovados de uma lista específica
     */
    public long getAlunosReprovados(List<Aluno> alunos) {
        return alunos.stream()
            .filter(a -> !a.isAprovado())
            .count();
    }
    
    /**
     * Calcula a porcentagem de aprovação de uma lista específica
     */
    public double getPorcentagemAprovacao(List<Aluno> alunos) {
        int total = alunos.size();
        if (total == 0) return 0.0;
        
        return (getAlunosAprovados(alunos) * 100.0) / total;
    }
    
    // ===== MÉTODOS ORIGINAIS =====
    /**
     * Agrupa alunos por faixa de desempenho
     */
    public Map<String, Long> getAlunosPorFaixa() {
        return alunoDAO.lerTodos().stream()
            .collect(Collectors.groupingBy(
                Aluno::getFaixaDesempenho,
                Collectors.counting()
            ));
    }
    
    /**
     * Retorna lista de alunos ordenada por nota (descendente)
     */
    public List<Aluno> getAlunosOrdenadosPorNota() {
        return alunoDAO.lerTodos().stream()
            .sorted((a, b) -> Double.compare(b.nota(), a.nota()))
            .collect(Collectors.toList());
    }
    
    /**
     * Gera texto com resumo das estatísticas
     */
    public String gerarResumoEstatisticas() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ESTATÍSTICAS DA TURMA ===\n");
        sb.append(String.format("Total de Alunos: %d\n", getTotalAlunos()));
        sb.append(String.format("Média Geral: %.2f\n", getMediaGeral()));
        sb.append(String.format("Maior Nota: %.2f\n", getMaiorNota()));
        sb.append(String.format("Menor Nota: %.2f\n", getMenorNota()));
        sb.append(String.format("Aprovados: %d\n", getAlunosAprovados()));
        sb.append(String.format("Reprovados: %d\n", getAlunosReprovados()));
        sb.append(String.format("Taxa de Aprovação: %.2f%%\n", getPorcentagemAprovacao()));
        
        return sb.toString();
    }
}
