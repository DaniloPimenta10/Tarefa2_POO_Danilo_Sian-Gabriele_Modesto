package model;

public abstract class Aluno implements Comparable<Aluno> {
    protected String nome;
    protected String matricula;
    protected boolean questionarioRespondido;
    private Curso curso;

    public Aluno(String n, String m) {
        this.nome = n;
        this.matricula = m;
        this.questionarioRespondido = false;
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public boolean isQuestionarioRespondido() {
        return questionarioRespondido;
    }

    public Curso getCurso() {
        return curso;
    }

    void setCurso(Curso curso) {
        this.curso = curso;
    }

    public String toString() {
        return this.nome + " (" + this.matricula + ")";
    }

    public boolean regular() {
        return questionarioRespondido;
    }

    public void cadastrarResposta() {
        this.questionarioRespondido = true;
    }

    public abstract String getTipo();

    /** Ordem natural: nome (sem diferenciar maiúsculas) e, em caso de empate, matrícula. */
    public int compareTo(Aluno outro) {
        int compNome = this.nome.compareToIgnoreCase(outro.nome);
        if (compNome != 0) {
            return compNome;
        }
        return this.matricula.compareToIgnoreCase(outro.matricula);
    }
}
