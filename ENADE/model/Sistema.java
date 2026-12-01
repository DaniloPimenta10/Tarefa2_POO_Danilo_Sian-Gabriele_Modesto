package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Sistema {
    private List<Area> areas;
    private List<Curso> cursos;
    private List<Aluno> alunos;

    public Sistema() {
        this.areas = new ArrayList<>();
        this.cursos = new ArrayList<>();
        this.alunos = new ArrayList<>();
    }

    public List<Area> getAreas() {
        return areas;
    }

    public List<Curso> getCursos() {
        return cursos;
    }

    public List<Aluno> getAlunos() {
        return alunos;
    }

    public void cadastrarArea(Area area) {
        this.areas.add(area);
    }

    public void cadastrarCurso(Curso curso, Area area) {
        this.cursos.add(curso);
        area.adicionarCurso(curso);
    }

    public void cadastrarAluno(Aluno aluno, Curso curso) {
        this.alunos.add(aluno);
        curso.adicionarAluno(aluno);
    }

    public List<Curso> cursosPorConceito(int conceito) {
            List<Curso> resultado = new ArrayList<>();
            for (Curso c : cursos) {
                if (c.calcularConceito() == conceito) {
                    resultado.add(c);
                }
            }
            Collections.sort(resultado); // Usa Comparable de Curso
            return resultado;
    }

    public List<Curso> cursosPorArea(String nomeArea) {
            Area a = buscarAreaNome(nomeArea);
            List<Curso> resultado = new ArrayList<>();
            if (a != null) {
                resultado.addAll(a.getCursos());
                Collections.sort(resultado, new ComparadorCursoDesempenho()); // Usa o Comparator
            }
            return resultado;
    }

    public List<Aluno> alunosIrregulares() {
            List<Aluno> resultado = new ArrayList<>();
            for (Aluno a : alunos) {
                if (!a.regular()) {
                    resultado.add(a);
                }
            }
            Collections.sort(resultado);  
            return resultado;
    }

    public Area areaDoCurso(Curso c) {
        for (Area a : areas) {
            if (a.getCursos().contains(c)) {
                return a;
            }
        }
        return null;
    }

    public Area buscarAreaNome(String nome) {
        for (Area a : areas) {
            if (a.getNome().equalsIgnoreCase(nome)) {
                return a;
            }
        }
        return null;
    }

    public Area buscarAreaCodigo(String codigo) {
        for (Area a : areas) {
            if (a.getCodigo().equals(codigo)) {
                return a;
            }
        }
        return null;
    }

    public Curso buscarCurso(String codigo) {
        for (Curso c : cursos) {
            if (c.getCodigo().equals(codigo)) {
                return c;
            }
        }
        return null;
    }

    public Aluno buscarAluno(String matricula) {
        for (Aluno a : alunos) {
            if (a.getMatricula().equals(matricula)) {
                return a;
            }
        }
        return null;
    }

    public Curso cursoAluno(Aluno aluno) {
        for (Curso c : cursos) {
            if (c.getAlunos().contains(aluno)) {
                return c;
            }
        }
        return null;
    }
}