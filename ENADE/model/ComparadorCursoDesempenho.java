package model;

import java.util.Comparator;

public class ComparadorCursoDesempenho implements Comparator<Curso> {

    public int compare(Curso c1, Curso c2) {
        int compMedia = Double.compare(c2.calcularMedia(), c1.calcularMedia());
        if (compMedia != 0) {
            return compMedia;
        }
        return c1.compareTo(c2);
    }
}