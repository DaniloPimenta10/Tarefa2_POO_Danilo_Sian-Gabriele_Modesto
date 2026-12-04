package model;

import java.util.ArrayList;
import java.util.List;

public class Curso implements Comparable<Curso> {
    private String codigo;
    private String nome;
    private List<Aluno> alunos;
    private Area area;

    public Curso(String c, String n) {
        this.codigo = c;
        this.nome = n;
        this.alunos = new ArrayList<>();
    }

    public String toString() {
        return this.nome + " - " + this.codigo;
    }

    public void adicionarAluno(Aluno a) {
        this.alunos.add(a);
        a.setCurso(this);
    }

    public Area getArea() {
        return area;
    }

    void setArea(Area area) {
        this.area = area;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public List<Aluno> getAlunos() {
        return alunos;
    }

    public double calcularMedia() {
        double media = 0.0;
        int quantidade = 0;

        for (Aluno a : alunos) {
            if (a instanceof Concluinte) {
                Concluinte c = (Concluinte) a;
                media += c.notaFinal();
                quantidade += 1;
            }
        }

        if (quantidade == 0) {
            return 0.0;
        }
        return media / quantidade;
    }

    public int calcularConceito() {
        double media = calcularMedia();
        if (media < 2.0) return 1;
        else if (media < 4.0) return 2;
        else if (media < 6.0) return 3;
        else if (media < 8.0) return 4;
        else return 5;
    }

    public List<Ingressante> ingressantes() {
        List<Ingressante> alunosIngressantes = new ArrayList<>();
        for (Aluno a : alunos) {
            if (a instanceof Ingressante) {
                alunosIngressantes.add((Ingressante) a);
            }
        }
        return alunosIngressantes;
    }

    public List<Ingressante> ingressantes(int s) {
        List<Ingressante> alunosIngressantes = new ArrayList<>();
        for (Aluno a : alunos) {
            if (a instanceof Ingressante) {
                Ingressante ing = (Ingressante) a;
                if (ing.getSemInicio() == s) {
                    alunosIngressantes.add(ing);
                }
            }
        }
        return alunosIngressantes;
    }

    public int compareTo(Curso outro) {
        int compNome = this.nome.compareToIgnoreCase(outro.nome);
        if (compNome != 0) {
            return compNome;
        }
        return this.codigo.compareToIgnoreCase(outro.codigo);
    }
}