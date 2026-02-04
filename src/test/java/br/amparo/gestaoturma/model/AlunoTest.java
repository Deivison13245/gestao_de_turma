package br.amparo.gestaoturma.model;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Testes unitários para a classe Aluno
 */
public class AlunoTest {
    
    private Aluno aluno;
    
    @Before
    public void setUp() {
        aluno = new Aluno(1, "João Silva", 17, 8.5);
    }
    
    @Test
    public void testAlunoValido() {
        assertNotNull(aluno);
        assertEquals("João Silva", aluno.nome());
        assertEquals(17, aluno.idade());
        assertEquals(8.5, aluno.nota(), 0.01);
    }
    
    @Test
    public void testNotaValida() {
        assertTrue(aluno.isNotaValida());
        
        Aluno alunoMin = new Aluno("Maria", 16, 0.0);
        assertTrue(alunoMin.isNotaValida());
        
        Aluno alunoMax = new Aluno("Pedro", 18, 10.0);
        assertTrue(alunoMax.isNotaValida());
    }
    
    @Test
    public void testNotaInvalida() {
        Aluno alunoNegativo = new Aluno("Ana", 15, -0.5);
        assertFalse(alunoNegativo.isNotaValida());
        
        Aluno alunoMaior = new Aluno("Carlos", 19, 10.5);
        assertFalse(alunoMaior.isNotaValida());
    }
    
    @Test
    public void testAprovado() {
        Aluno aprovado = new Aluno("João", 17, 6.0);
        assertTrue(aprovado.isAprovado());
        
        Aluno reprovado = new Aluno("Maria", 16, 5.9);
        assertFalse(reprovado.isAprovado());
    }
    
    @Test
    public void testFaixaDesempenho() {
        Aluno excelente = new Aluno("João", 17, 9.5);
        assertEquals("Excelente", excelente.getFaixaDesempenho());
        
        Aluno bom = new Aluno("Maria", 16, 7.5);
        assertEquals("Bom", bom.getFaixaDesempenho());
        
        Aluno satisfatorio = new Aluno("Pedro", 18, 6.5);
        assertEquals("Satisfatório", satisfatorio.getFaixaDesempenho());
        
        Aluno insuficiente = new Aluno("Ana", 15, 4.5);
        assertEquals("Insuficiente", insuficiente.getFaixaDesempenho());
    }
    
    @Test
    public void testConstrutorSecundario() {
        Aluno alunoSemId = new Aluno("Teste", 16, 7.0);
        assertEquals(0, alunoSemId.id());
        assertEquals("Teste", alunoSemId.nome());
    }
}
