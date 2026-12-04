package dao;

import excecao.PersistenciaException;
import excecao.SistemaException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import model.Aluno;
import model.Area;
import model.Concluinte;
import model.Curso;
import model.Ingressante;
import model.Sistema;

/**
 * Persistência em um único arquivo texto. Uma linha por objeto, começando pelo tipo:
 *   AREA;codigo;nome
 *   CURSO;codigo;nome;codigoArea
 *   INGRESSANTE;matricula;nome;questionario;semestre;codigoCurso
 *   CONCLUINTE;matricula;nome;questionario;presente;notaFG;notaCE;codigoCurso
 */

public class SistemaDAOArquivoTexto implements SistemaDAO {
    private static final String SEP = ";";
    private final Path arquivo;

    public SistemaDAOArquivoTexto(String caminho) {
        this.arquivo = Paths.get(caminho);
    }

    @Override
    public void salvar(Sistema s) throws PersistenciaException {
        Path temp = Paths.get(arquivo.toString() + ".tmp");
        // Grava num arquivo temporário e só então substitui o original: uma falha no meio não corrompe os dados.
        try (BufferedWriter w = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            for (Area a : s.getAreas()) {
                linha(w, "AREA", a.getCodigo(), a.getNome());
            }
            for (Curso c : s.getCursos()) {
                linha(w, "CURSO", c.getCodigo(), c.getNome(), c.getArea().getCodigo());
            }
            for (Aluno a : s.getAlunos()) {
                String codCurso = a.getCurso().getCodigo();
                if (a instanceof Ingressante) {
                    Ingressante i = (Ingressante) a;
                    linha(w, i.getTipo(), i.getMatricula(), i.getNome(),
                            String.valueOf(i.isQuestionarioRespondido()),
                            String.valueOf(i.getSemInicio()), codCurso);
                } else if (a instanceof Concluinte) {
                    Concluinte c = (Concluinte) a;
                    linha(w, c.getTipo(), c.getMatricula(), c.getNome(),
                            String.valueOf(c.isQuestionarioRespondido()),
                            String.valueOf(c.isPresente()),
                            Double.toString(c.getNotaFormacaoGeral()),   // sem arredondar
                            Double.toString(c.getNotaComponenteEspecifico()), codCurso);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível gravar o arquivo de dados (" + arquivo + ").", e);
        }
        try {
            Files.move(temp, arquivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível atualizar o arquivo de dados (" + arquivo + ").", e);
        }
    }

    private static void linha(BufferedWriter w, String... campos) throws IOException {
        w.write(String.join(SEP, campos));
        w.newLine();
    }

    @Override
    public List<String> carregar(Sistema s) throws PersistenciaException {
        List<String> problemas = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return problemas; // primeira execução: começa sem dados
        }

        List<String[]> areas = new ArrayList<>();
        List<String[]> cursos = new ArrayList<>();
        List<String[]> alunos = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int n = 0;
            while ((linha = r.readLine()) != null) {
                n++;
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] p = linha.split(SEP, -1);
                // guarda o número da linha no fim para poder reportar erros
                String[] comNumero = new String[p.length + 1];
                System.arraycopy(p, 0, comNumero, 0, p.length);
                comNumero[p.length] = String.valueOf(n);
                switch (p[0]) {
                    case "AREA": areas.add(comNumero); break;
                    case "CURSO": cursos.add(comNumero); break;
                    case "INGRESSANTE":
                    case "CONCLUINTE": alunos.add(comNumero); break;
                    default: problemas.add("Linha " + n + ": tipo desconhecido '" + p[0] + "'.");
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível ler o arquivo de dados (" + arquivo + ").", e);
        }

        // Ordem de reconstrução: áreas -> cursos -> alunos (cada um depende do anterior),
        // independente da ordem das linhas no arquivo.
        for (String[] p : areas) {
            tentar(problemas, p, 3, () -> s.cadastrarArea(new Area(p[2], p[1])));
        }
        for (String[] p : cursos) {
            tentar(problemas, p, 4, () -> s.cadastrarCurso(new Curso(p[1], p[2]), s.obterArea(p[3])));
        }
        for (String[] p : alunos) {
            if (p[0].equals("INGRESSANTE")) {
                tentar(problemas, p, 6, () -> {
                    Ingressante i = new Ingressante(p[2], p[1], Integer.parseInt(p[4]));
                    if (Boolean.parseBoolean(p[3])) {
                        i.cadastrarResposta();
                    }
                    s.cadastrarAluno(i, s.obterCurso(p[5]));
                });
            } else {
                tentar(problemas, p, 8, () -> {
                    Concluinte c = new Concluinte(p[2], p[1], Boolean.parseBoolean(p[3]),
                            Boolean.parseBoolean(p[4]), Double.parseDouble(p[5]), Double.parseDouble(p[6]));
                    s.cadastrarAluno(c, s.obterCurso(p[7]));
                });
            }
        }

        if (!problemas.isEmpty()) {
            guardarCopia(); // o próximo salvar() reescreve o arquivo; mantém o original por segurança
        }
        return problemas;
    }

    private void tentar(List<String> problemas, String[] p, int camposEsperados, Runnable acao) {
        String numLinha = p[p.length - 1];
        if (p.length - 1 != camposEsperados) {
            problemas.add("Linha " + numLinha + ": número de campos incorreto.");
            return;
        }
        try {
            acao.run();
        } catch (NumberFormatException e) {
            problemas.add("Linha " + numLinha + ": valor numérico inválido.");
        } catch (SistemaException e) {
            problemas.add("Linha " + numLinha + ": " + e.getMessage());
        }
    }

    private void guardarCopia() {
        try {
            Files.copy(arquivo, Paths.get(arquivo.toString() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // cópia é só um extra; se falhar, segue sem ela
        }
    }
}
