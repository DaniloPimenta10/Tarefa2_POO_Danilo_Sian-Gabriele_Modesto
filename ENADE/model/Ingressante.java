package model;

public class Ingressante extends Aluno {
    private int semInicio;

    public Ingressante(String n, String m, int s) {
        super(n, m);
        this.semInicio = s;
    }

    public int getSemInicio() {
        return semInicio;
    }

    public String toString() {
        return super.toString() + " - INGRESSANTE";
    }

    public String getTipo() {
        return "INGRESSANTE";
    }
}