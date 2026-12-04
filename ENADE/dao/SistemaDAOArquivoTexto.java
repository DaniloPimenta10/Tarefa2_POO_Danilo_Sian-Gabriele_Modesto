package dao;

import excecao.PersistenciaException;
import excecao.SistemaException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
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
 * As linhas são gravadas na ordem áreas, cursos, alunos, para que cada uma
 * encontre o que precisa já carregado.
 */
public class SistemaDAOArquivoTexto implements SistemaDAO {
    private String arquivo;

    public SistemaDAOArquivoTexto(String arquivo) {
        this.arquivo = arquivo;
    }

    public void salvar(Sistema s) throws PersistenciaException {
        BufferedWriter buff = null;
        try {
            buff = new BufferedWriter(new FileWriter(arquivo));
            for (Area a : s.getAreas()) {
                escrever(buff, "AREA;" + a.getCodigo() + ";" + a.getNome());
            }
            for (Curso c : s.getCursos()) {
                escrever(buff, "CURSO;" + c.getCodigo() + ";" + c.getNome() + ";" + c.getArea().getCodigo());
            }
            for (Aluno a : s.getAlunos()) {
                String codCurso = a.getCurso().getCodigo();
                if (a instanceof Ingressante) {
                    Ingressante i = (Ingressante) a;
                    escrever(buff, i.getTipo() + ";" + i.getMatricula() + ";" + i.getNome() + ";"
                            + i.isQuestionarioRespondido() + ";" + i.getSemInicio() + ";" + codCurso);
                } else if (a instanceof Concluinte) {
                    Concluinte c = (Concluinte) a;
                    escrever(buff, c.getTipo() + ";" + c.getMatricula() + ";" + c.getNome() + ";"
                            + c.isQuestionarioRespondido() + ";" + c.isPresente() + ";"
                            + c.getNotaFormacaoGeral() + ";" + c.getNotaComponenteEspecifico() + ";" + codCurso);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível gravar o arquivo de dados (" + arquivo + ").");
        } finally {
            fechar(buff);
        }
    }

    public List<String> carregar(Sistema s) throws PersistenciaException {
        List<String> problemas = new ArrayList<>();
        List<String> linhas = new ArrayList<>();
        BufferedReader buff = null;
        try {
            buff = new BufferedReader(new FileReader(arquivo));
            String linha = buff.readLine();
            int numero = 1;
            while (linha != null) {
                linhas.add(linha);
                if (!linha.trim().isEmpty()) {
                    try {
                        carregarLinha(s, linha);
                    } catch (NumberFormatException e) {
                        problemas.add("Linha " + numero + ": valor numérico inválido.");
                    } catch (ArrayIndexOutOfBoundsException e) {
                        problemas.add("Linha " + numero + ": número de campos incorreto.");
                    } catch (SistemaException e) {
                        problemas.add("Linha " + numero + ": " + e.getMessage());
                    }
                }
                linha = buff.readLine();
                numero++;
            }
        } catch (FileNotFoundException e) {
            return problemas; // primeira execução: começa sem dados
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível ler o arquivo de dados (" + arquivo + ").");
        } finally {
            fechar(buff);
        }

        if (!problemas.isEmpty()) {
            guardarCopia(linhas); // o próximo salvar() reescreve o arquivo; mantém o original por segurança
        }
        return problemas;
    }

    private void carregarLinha(Sistema s, String linha) throws SistemaException {
        String[] p = linha.split(";", -1);
        if (p[0].equals("AREA")) {
            exigirCampos(p, 3);
            s.cadastrarArea(new Area(p[2], p[1]));
        } else if (p[0].equals("CURSO")) {
            exigirCampos(p, 4);
            s.cadastrarCurso(new Curso(p[1], p[2]), s.obterArea(p[3]));
        } else if (p[0].equals("INGRESSANTE")) {
            exigirCampos(p, 6);
            Ingressante i = new Ingressante(p[2], p[1], Integer.parseInt(p[4]));
            if (Boolean.parseBoolean(p[3])) {
                i.cadastrarResposta();
            }
            s.cadastrarAluno(i, s.obterCurso(p[5]));
        } else if (p[0].equals("CONCLUINTE")) {
            exigirCampos(p, 8);
            Concluinte c = new Concluinte(p[2], p[1], Boolean.parseBoolean(p[3]),
                    Boolean.parseBoolean(p[4]), Double.parseDouble(p[5]), Double.parseDouble(p[6]));
            s.cadastrarAluno(c, s.obterCurso(p[7]));
        } else {
            throw new PersistenciaException("tipo desconhecido '" + p[0] + "'.");
        }
    }

    private void exigirCampos(String[] campos, int esperado) throws PersistenciaException {
        if (campos.length != esperado) {
            throw new PersistenciaException("número de campos incorreto.");
        }
    }

    private void escrever(BufferedWriter buff, String linha) throws IOException {
        buff.write(linha);
        buff.write("\n");
    }

    private void fechar(BufferedWriter buff) {
        if (buff != null) {
            try {
                buff.close();
            } catch (IOException e) {
                // nada a fazer
            }
        }
    }

    private void fechar(BufferedReader buff) {
        if (buff != null) {
            try {
                buff.close();
            } catch (IOException e) {
                // nada a fazer
            }
        }
    }

    private void guardarCopia(List<String> linhas) {
        BufferedWriter buff = null;
        try {
            buff = new BufferedWriter(new FileWriter(arquivo + ".bak"));
            for (String l : linhas) {
                escrever(buff, l);
            }
        } catch (IOException e) {
            // a cópia é só um extra; se falhar, segue sem ela
        } finally {
            fechar(buff);
        }
    }
}
