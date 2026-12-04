package model;

import excecao.DadoInvalidoException;
import excecao.IdentificadorDuplicadoException;
import excecao.ItemNaoEncontradoException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Sistema {
    // Buscas por código/matrícula são o caso mais frequente -> Map (busca direta, sem percorrer tudo).
    // LinkedHashMap mantém a ordem de cadastro (percurso e arquivo de persistência previsíveis).
    private final Map<String, Area> areas = new LinkedHashMap<>();
    private final Map<String, Curso> cursos = new LinkedHashMap<>();
    private final Map<String, Aluno> alunos = new LinkedHashMap<>();

    public Collection<Area> getAreas() {
        return Collections.unmodifiableCollection(areas.values());
    }

    public Collection<Curso> getCursos() {
        return Collections.unmodifiableCollection(cursos.values());
    }

    public Collection<Aluno> getAlunos() {
        return Collections.unmodifiableCollection(alunos.values());
    }

    /** O ';' é o separador do arquivo de persistência, então não pode aparecer nos textos. */
    private static void validarTexto(String campo, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DadoInvalidoException(campo + " não pode ser vazio.");
        }
        if (valor.contains(";")) {
            throw new DadoInvalidoException(campo + " não pode conter o caractere ';'.");
        }
    }

    public void cadastrarArea(Area area) {
        validarTexto("O nome da área", area.getNome());
        validarTexto("O código da área", area.getCodigo());
        if (buscarAreaCodigo(area.getCodigo()) != null) {
            throw new IdentificadorDuplicadoException("Já existe uma área cadastrada com o código " + area.getCodigo() + ".");
        }
        if (buscarAreaNome(area.getNome()) != null) {
            throw new IdentificadorDuplicadoException("Já existe uma área cadastrada com o nome " + area.getNome() + ".");
        }
        this.areas.put(area.getCodigo(), area);
    }

    public void cadastrarCurso(Curso curso, Area area) {
        if (area == null) {
            throw new ItemNaoEncontradoException("Área não encontrada.");
        }
        validarTexto("O nome do curso", curso.getNome());
        validarTexto("O código do curso", curso.getCodigo());
        if (buscarCurso(curso.getCodigo()) != null) {
            throw new IdentificadorDuplicadoException("Já existe um curso cadastrado com o código " + curso.getCodigo() + ".");
        }
        this.cursos.put(curso.getCodigo(), curso);
        area.adicionarCurso(curso);
    }

    public void cadastrarAluno(Aluno aluno, Curso curso) {
        if (curso == null) {
            throw new ItemNaoEncontradoException("Curso não encontrado.");
        }
        validarTexto("O nome do aluno", aluno.getNome());
        validarTexto("A matrícula do aluno", aluno.getMatricula());
        if (buscarAluno(aluno.getMatricula()) != null) {
            throw new IdentificadorDuplicadoException("Já existe um aluno cadastrado com a matrícula " + aluno.getMatricula() + ".");
        }
        if (aluno instanceof Ingressante && ((Ingressante) aluno).getSemInicio() <= 0) {
            throw new DadoInvalidoException("O semestre de ingresso deve ser maior que zero.");
        }
        this.alunos.put(aluno.getMatricula(), aluno);
        curso.adicionarAluno(aluno);
    }

    public List<Curso> cursosPorConceito(int conceito) {
        if (conceito < 1 || conceito > 5) {
            throw new DadoInvalidoException("Conceito inválido! Digite um valor entre 1 e 5.");
        }
        List<Curso> resultado = new ArrayList<>();
        for (Curso c : cursos.values()) {
            if (c.calcularConceito() == conceito) {
                resultado.add(c);
            }
        }
        Collections.sort(resultado); // ordem natural de Curso (Comparable): nome, depois código
        return resultado;
    }

    public List<Curso> cursosPorArea(String nomeArea) {
        Area a = buscarAreaNome(nomeArea);
        List<Curso> resultado = new ArrayList<>();
        if (a != null) {
            resultado.addAll(a.getCursos());
            Collections.sort(resultado, new ComparadorCursoDesempenho());
        }
        return resultado;
    }

    public List<Aluno> alunosIrregulares() {
        List<Aluno> resultado = new ArrayList<>();
        for (Aluno a : alunos.values()) {
            if (!a.regular()) {
                resultado.add(a);
            }
        }
        Collections.sort(resultado); // ordem natural de Aluno (Comparable): nome, depois matrícula
        return resultado;
    }

    public Area areaDoCurso(Curso c) {
        return c.getArea();
    }

    public Curso cursoAluno(Aluno aluno) {
        return aluno.getCurso();
    }

    public Area buscarAreaNome(String nome) {
        if (nome == null) {
            return null;
        }
        for (Area a : areas.values()) {
            if (a.getNome().equalsIgnoreCase(nome.trim())) {
                return a;
            }
        }
        return null;
    }

    public Area buscarAreaCodigo(String codigo) {
        return areas.get(codigo);
    }

    public Curso buscarCurso(String codigo) {
        return cursos.get(codigo);
    }

    public Aluno buscarAluno(String matricula) {
        return alunos.get(matricula);
    }

    // Versões que lançam exceção quando o item não existe (usadas pela interação com o usuário)
    public Area obterArea(String codigo) {
        Area a = buscarAreaCodigo(codigo);
        if (a == null) {
            throw new ItemNaoEncontradoException("Área não encontrada.");
        }
        return a;
    }

    public Curso obterCurso(String codigo) {
        Curso c = buscarCurso(codigo);
        if (c == null) {
            throw new ItemNaoEncontradoException("Curso não encontrado.");
        }
        return c;
    }

    public Aluno obterAluno(String matricula) {
        Aluno a = buscarAluno(matricula);
        if (a == null) {
            throw new ItemNaoEncontradoException("Aluno não encontrado.");
        }
        return a;
    }
}
