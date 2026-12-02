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
        if (area.getNome() == null || area.getNome().trim().isEmpty() ||
            area.getCodigo() == null || area.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome e código da área não podem ser vazios.");
        }
        if (buscarAreaCodigo(area.getCodigo()) != null) {
            throw new IllegalArgumentException("Já existe uma área cadastrada com o código " + area.getCodigo() + ".");
        }
        if (buscarAreaNome(area.getNome()) != null) {
            throw new IllegalArgumentException("Já existe uma área cadastrada com o nome " + area.getNome() + ".");
        }
        this.areas.add(area);
    }

    public void cadastrarCurso(Curso curso, Area area) {
        if (area == null) {
            throw new IllegalArgumentException("Área não encontrada.");
        }
        if (curso.getNome() == null || curso.getNome().trim().isEmpty() ||
            curso.getCodigo() == null || curso.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome e código do curso não podem ser vazios.");
        }
        if (buscarCurso(curso.getCodigo()) != null) {
            throw new IllegalArgumentException("Já existe um curso cadastrado com o código " + curso.getCodigo() + ".");
        }
        this.cursos.add(curso);
        area.adicionarCurso(curso);
    }

    public void cadastrarAluno(Aluno aluno, Curso curso) {
        if (curso == null) {
            throw new IllegalArgumentException("Curso não encontrado.");
        }
        if (aluno.getNome() == null || aluno.getNome().trim().isEmpty() ||
            aluno.getMatricula() == null || aluno.getMatricula().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome e matrícula do aluno não podem ser vazios.");
        }
        if (buscarAluno(aluno.getMatricula()) != null) {
            throw new IllegalArgumentException("Já existe um aluno cadastrado com a matrícula " + aluno.getMatricula() + ".");
        }
        if (aluno instanceof Ingressante && ((Ingressante) aluno).getSemInicio() <= 0) {
            throw new IllegalArgumentException("O semestre de ingresso deve ser maior que zero.");
        }
        this.alunos.add(aluno);
        curso.adicionarAluno(aluno);
    }

    public List<Curso> cursosPorConceito(int conceito) {
        if (conceito < 1 || conceito > 5) {
            throw new IllegalArgumentException("Conceito inválido! Digite um valor entre 1 e 5.");
        }
        List<Curso> resultado = new ArrayList<>();
        for (Curso c : cursos) {
            if (c.calcularConceito() == conceito) {
                resultado.add(c);
            }
        }
        Collections.sort(resultado);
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