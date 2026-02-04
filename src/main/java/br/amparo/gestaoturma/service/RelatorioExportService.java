package br.amparo.gestaoturma.service;

import br.amparo.gestaoturma.dao.AlunoDAO;
import br.amparo.gestaoturma.model.Aluno;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Serviço para exportar relatórios em diferentes formatos
 */
public class RelatorioExportService {
    private final AlunoDAO alunoDAO;
    private final EstatisticaService estatisticaService;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    
    public RelatorioExportService(AlunoDAO alunoDAO, EstatisticaService estatisticaService) {
        this.alunoDAO = alunoDAO;
        this.estatisticaService = estatisticaService;
    }
    
    /**
     * Exporta relatório em formato TXT
     */
    public void exportarTXT(String nomeArquivo) throws IOException {
        try (FileWriter writer = new FileWriter(nomeArquivo)) {
            writer.write("GESTÃO DE TURMA - RELATÓRIO DE ALUNOS\n");
            writer.write("Gerado em: " + LocalDateTime.now().format(formatter) + "\n");
            writer.write("=".repeat(80) + "\n\n");
            
            // LEGENDA DE MÉTRICAS
            writer.write("LEGENDA - O QUE SIGNIFICA CADA MÉTRICA?\n");
            writer.write("-".repeat(80) + "\n");
            writer.write("• Média Geral: Soma de todas as notas dividida pela quantidade de alunos\n");
            writer.write("• Maior Nota: A nota máxima alcançada entre todos os alunos cadastrados\n");
            writer.write("• Menor Nota: A nota mínima entre todos os alunos cadastrados\n");
            writer.write("• Total de Alunos: Quantidade total de alunos cadastrados no sistema\n");
            writer.write("• Aprovados: Alunos com nota >= 7.0 (conforme critério de aprovação)\n");
            writer.write("• Reprovados: Alunos com nota < 7.0 (abaixo do critério de aprovação)\n");
            writer.write("• Taxa de Aprovação: Percentual = (Aprovados / Total) × 100\n");
            writer.write("• Faixa de Desempenho: Excelente (8.0-10.0), Bom (7.0-7.9), \n");
            writer.write("                      Insuficiente (0.0-6.9)\n");
            writer.write("-".repeat(80) + "\n\n");
            
            // Estatísticas gerais
            writer.write("RESUMO ESTATÍSTICO\n");
            writer.write("-".repeat(80) + "\n");
            writer.write(estatisticaService.gerarResumoEstatisticas());
            writer.write("\n" + "=".repeat(80) + "\n\n");
            
            // Listagem de alunos
            writer.write("LISTAGEM DETALHADA DE ALUNOS (Ordenado por Nota - Maior para Menor)\n");
            writer.write("-".repeat(80) + "\n");
            writer.write(String.format("%-5s | %-20s | %-8s | %-8s | %-15s | %-12s\n", 
                "ID", "Nome", "Idade", "Nota", "Status", "Desempenho"));
            writer.write("-".repeat(80) + "\n");
            
            for (Aluno aluno : estatisticaService.getAlunosOrdenadosPorNota()) {
                String status = aluno.isAprovado() ? "Aprovado" : "Reprovado";
                writer.write(String.format("%-5d | %-20s | %-8d | %-8.2f | %-15s | %-12s\n",
                    aluno.id(),
                    aluno.nome(),
                    aluno.idade(),
                    aluno.nota(),
                    status,
                    aluno.getFaixaDesempenho()));
            }
            
            writer.write("\n" + "=".repeat(80) + "\n");
            writer.write("FIM DO RELATÓRIO\n");
        }
    }
    
    /**
     * Exporta relatório em formato CSV
     */
    public void exportarCSV(String nomeArquivo) throws IOException {
        try (FileWriter writer = new FileWriter(nomeArquivo)) {
            // Cabeçalho com descrição
            writer.write("# GESTÃO DE TURMA - RELATÓRIO EM CSV\n");
            writer.write("# Gerado em: " + LocalDateTime.now().format(formatter) + "\n");
            writer.write("# LEGENDA: Média Geral = Soma de notas / Quantidade de alunos\n");
            writer.write("#          Status = Aprovado (nota >= 7.0) ou Reprovado (nota < 7.0)\n");
            writer.write("#          Desempenho = Excelente (8.0-10.0), Bom (7.0-7.9), Insuficiente (0.0-6.9)\n\n");
            
            writer.write("ID,Nome,Idade,Nota,Status,Desempenho\n");
            
            for (Aluno aluno : alunoDAO.lerTodos()) {
                String status = aluno.isAprovado() ? "Aprovado" : "Reprovado";
                writer.write(String.format("%d,%s,%d,%.2f,%s,%s\n",
                    aluno.id(),
                    aluno.nome(),
                    aluno.idade(),
                    aluno.nota(),
                    status,
                    aluno.getFaixaDesempenho()));
            }
        }
    }
    
    /**
     * Exporta apenas estatísticas em formato TXT
     */
    public void exportarEstatisticasTXT(String nomeArquivo) throws IOException {
        try (FileWriter writer = new FileWriter(nomeArquivo)) {
            writer.write("GESTÃO DE TURMA - RELATÓRIO DE ESTATÍSTICAS\n");
            writer.write("Gerado em: " + LocalDateTime.now().format(formatter) + "\n");
            writer.write("=".repeat(60) + "\n\n");
            writer.write(estatisticaService.gerarResumoEstatisticas());
        }
    }
}
