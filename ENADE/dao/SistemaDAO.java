package dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;
import model.Aluno;
import model.Area;
import model.Concluinte;
import model.Curso;
import model.Ingressante;
import model.Sistema;

public class SistemaDAO {
    private static final String ARQUIVO_DADOS = "dados.txt";

    public static void salvar(Sistema s) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO_DADOS))) {
            for (Area a : s.getAreas()) {
                writer.write("AREA;" + a.getCodigo() + ";" + a.getNome());
                writer.newLine();
            }

            for (Curso c : s.getCursos()) {
                Area area = s.areaDoCurso(c);
                String codArea = (area != null) ? area.getCodigo() : "";
                writer.write("CURSO;" + c.getCodigo() + ";" + c.getNome() + ";" + codArea);
                writer.newLine();
            }

            for (Aluno a : s.getAlunos()) {
                Curso curso = s.cursoAluno(a);
                String codCurso = (curso != null) ? curso.getCodigo() : "";

                if (a instanceof Ingressante) {
                    Ingressante ing = (Ingressante) a;
                    writer.write(String.format(Locale.US, "%s;%s;%s;%b;%d;%s",
                            ing.getTipo(), ing.getMatricula(), ing.getNome(),
                            ing.isQuestionarioRespondido(), ing.getSemInicio(), codCurso));
                    writer.newLine();
                } else if (a instanceof Concluinte) {
                    Concluinte conc = (Concluinte) a;
                    writer.write(String.format(Locale.US, "%s;%s;%s;%b;%b;%.2f;%.2f;%s",
                            conc.getTipo(), conc.getMatricula(), conc.getNome(),
                            conc.isQuestionarioRespondido(), conc.isPresente(),
                            conc.getNotaFormacaoGeral(), conc.getNotaComponenteEspecifico(), codCurso));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar os dados no arquivo de persistência.");
        }
    }

    public static void carregar(Sistema s) {
        File arquivo = new File(ARQUIVO_DADOS);
        if (!arquivo.exists()) {
            return; 
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linha.split(";");
                String tipo = partes[0];

                switch (tipo) {
                    case "AREA":
                        s.cadastrarArea(new Area(partes[2], partes[1]));
                        break;

                    case "CURSO":
                        Area area = s.buscarAreaCodigo(partes[3]);
                        if (area != null) {
                            s.cadastrarCurso(new Curso(partes[1], partes[2]), area);
                        }
                        break;

                    case "INGRESSANTE":
                        Curso cursoIng = s.buscarCurso(partes[5]);
                        if (cursoIng != null) {
                            Ingressante ing = new Ingressante(partes[2], partes[1], Integer.parseInt(partes[4]));
                            if (Boolean.parseBoolean(partes[3])) {
                                ing.cadastrarResposta();
                            }
                            s.cadastrarAluno(ing, cursoIng);
                        }
                        break;

                    case "CONCLUINTE":
                        Curso cursoConc = s.buscarCurso(partes[7]);
                        if (cursoConc != null) {
                            boolean resp = Boolean.parseBoolean(partes[3]);
                            boolean pres = Boolean.parseBoolean(partes[4]);
                            double n1 = Double.parseDouble(partes[5]);
                            double n2 = Double.parseDouble(partes[6]);
                            Concluinte conc = new Concluinte(partes[2], partes[1], resp, pres, n1, n2);
                            s.cadastrarAluno(conc, cursoConc);
                        }
                        break;
                }
            }
        } catch (IOException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Erro ao ler o arquivo de persistência. Alguns dados podem não ter sido carregados.");
        }
    }
}