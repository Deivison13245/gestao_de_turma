package br.amparo.gestaoturma.service;

import br.amparo.gestaoturma.model.Turma;
import br.amparo.gestaoturma.dao.TurmaDAO;
import java.util.List;

/**
 * Service para gerenciar operações de turmas
 */
public class TurmaService {
    private final TurmaDAO turmaDAO;
    
    public TurmaService() {
        this.turmaDAO = new TurmaDAO();
    }
    
    /**
     * Cria uma nova turma
     */
    public int criarTurma(String nome, String serie, String turno, String ano) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome da turma não pode ser vazio");
        }
        if (serie == null || serie.trim().isEmpty()) {
            throw new IllegalArgumentException("Série não pode ser vazia");
        }
        if (turno == null || turno.trim().isEmpty()) {
            throw new IllegalArgumentException("Turno não pode ser vazio");
        }
        if (ano == null || ano.trim().isEmpty()) {
            throw new IllegalArgumentException("Ano não pode ser vazio");
        }
        
        Turma turma = new Turma(0, nome.trim(), serie.trim(), turno.trim(), ano.trim());
        return turmaDAO.criar(turma);
    }
    
    /**
     * Obtém uma turma por ID
     */
    public Turma obterTurma(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID deve ser maior que 0");
        }
        return turmaDAO.lerPorId(id);
    }
    
    /**
     * Obtém todas as turmas
     */
    public List<Turma> obterTodasAsTurmas() {
        return turmaDAO.lerTodas();
    }
    
    /**
     * Atualiza uma turma
     */
    public void atualizarTurma(int id, String nome, String serie, String turno, String ano) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID deve ser maior que 0");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome da turma não pode ser vazio");
        }
        
        Turma turma = new Turma(id, nome.trim(), serie.trim(), turno.trim(), ano.trim());
        turmaDAO.atualizar(turma);
    }
    
    /**
     * Deleta uma turma
     */
    public void deletarTurma(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID deve ser maior que 0");
        }
        turmaDAO.deletar(id);
    }
    
    /**
     * Obtém a descrição formatada de uma turma
     */
    public String obterDescricaoTurma(int id) {
        Turma turma = obterTurma(id);
        if (turma != null) {
            return turma.getDescricao();
        }
        return "Turma desconhecida";
    }
    
    /**
     * Verifica se uma turma existe
     */
    public boolean turmaExiste(int id) {
        return obterTurma(id) != null;
    }
    
    /**
     * Conta o total de turmas
     */
    public int contarTurmas() {
        return turmaDAO.contar();
    }
}
