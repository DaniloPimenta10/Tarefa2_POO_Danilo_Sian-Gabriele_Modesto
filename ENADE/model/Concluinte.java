package model;

import excecao.DadoInvalidoException;

public class Concluinte extends Aluno {
    private double notaFormacaoGeral;
    private double notaComponenteEspecifico;
    private boolean presente;

    public Concluinte(String n, String m) {
        super(n, m);
        this.notaFormacaoGeral = 0.0;
        this.notaComponenteEspecifico = 0.0;
        this.presente = false;
    }

    public Concluinte(String n, String m, boolean questionarioRespondido, boolean presente, double n1, double n2) throws DadoInvalidoException {
        super(n, m);
        validarNotas(n1, n2);
        this.questionarioRespondido = questionarioRespondido;
        this.presente = presente;
        this.notaFormacaoGeral = n1;
        this.notaComponenteEspecifico = n2;
    }

    public double getNotaFormacaoGeral() {
        return notaFormacaoGeral;
    }

    public double getNotaComponenteEspecifico() {
        return notaComponenteEspecifico;
    }

    public boolean isPresente() {
        return presente;
    }

    public void cadastrarProva(double n1, double n2) throws DadoInvalidoException {
        validarNotas(n1, n2);
        this.notaFormacaoGeral = n1;
        this.notaComponenteEspecifico = n2;
        this.presente = true;
    }

    private static void validarNotas(double n1, double n2) throws DadoInvalidoException {
        if (Double.isNaN(n1) || Double.isNaN(n2) || n1 < 0.0 || n1 > 10.0 || n2 < 0.0 || n2 > 10.0) {
            throw new DadoInvalidoException("As notas devem estar no intervalo de 0 a 10.");
        }
    }

    public double notaFinal() {
        return (3 * notaFormacaoGeral + 7 * notaComponenteEspecifico) / 10.0;
    }

    public String toString() {
        return super.toString() + " - CONCLUINTE";
    }

    public boolean regular() {
        return super.regular() && presente;
    }

    public String getTipo() {
        return "CONCLUINTE";
    }

}