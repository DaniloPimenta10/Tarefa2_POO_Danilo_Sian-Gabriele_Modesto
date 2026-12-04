package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Area {
    private String nome;
    private String codigo;
    private List<Curso> cursos;

    public Area(String nome, String codigo) {
        this.nome = nome;
        this.codigo = codigo;
        this.cursos = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public List<Curso> getCursos() {
        return Collections.unmodifiableList(cursos);
    }

    public String getCodigo() {
        return codigo;
    }

    public String toString() {
        return this.nome + " (" + this.codigo + ")";
    }

    public void adicionarCurso(Curso c) {
        this.cursos.add(c);
        c.setArea(this);
    }
}
