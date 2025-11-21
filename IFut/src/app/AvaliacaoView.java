package app;

import model.Avaliacao;
import model.Usuario;
import model.Quadra;
import persistencia.AvaliacaoDAO;
import persistencia.ConnectionFactory;
import persistencia.UsuarioDAO;
import persistencia.QuadraDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

public class AvaliacaoView extends JFrame {
    private JTextField idField, avaliadorIdField, quadraIdField, notaField;
    private JTextArea comentarioArea;
    private JTable tabelaAvaliacoes;
    private DefaultTableModel tableModel;
    private JTextArea outputArea;
    
    private AvaliacaoDAO avaliacaoDAO = new AvaliacaoDAO();
    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private QuadraDAO quadraDAO = new QuadraDAO();

    public AvaliacaoView() {
        setTitle("Gerenciar Avaliações");
        setSize(1000, 800);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        carregarAvaliacoes();
    }

    private void initUI() {
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Dados da Avaliação"));
        formPanel.setMaximumSize(new Dimension(980, 180));

        idField = new JTextField();
        avaliadorIdField = new JTextField();
        quadraIdField = new JTextField();
        notaField = new JTextField();
        comentarioArea = new JTextArea(3, 20);
        JScrollPane comentarioScroll = new JScrollPane(comentarioArea);
        
        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("ID do Avaliador:"));
        formPanel.add(avaliadorIdField);
        formPanel.add(new JLabel("ID da Quadra:"));
        formPanel.add(quadraIdField);
        formPanel.add(new JLabel("Nota (1-10):"));
        formPanel.add(notaField);
        formPanel.add(new JLabel("Comentário:"));
        formPanel.add(comentarioScroll);

        mainPanel.add(formPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Ações"));
        buttonPanel.setMaximumSize(new Dimension(980, 80));

        JButton btnSalvar = new JButton("Salvar");
        JButton btnListar = new JButton("Listar Todas");
        JButton btnBuscar = new JButton("Buscar por ID");
        JButton btnBuscarQuadra = new JButton("Buscar por Quadra");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnDeletar = new JButton("Deletar");
        JButton btnEstatisticas = new JButton("Estatísticas");
        JButton btnLimpar = new JButton("Limpar Campos");


        buttonPanel.add(btnSalvar);
        buttonPanel.add(btnListar);
        buttonPanel.add(btnBuscar);
        buttonPanel.add(btnBuscarQuadra);
        buttonPanel.add(btnAtualizar);
        buttonPanel.add(btnDeletar);
        buttonPanel.add(btnEstatisticas);
        buttonPanel.add(btnLimpar);

        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel tabelaPanel = new JPanel(new BorderLayout());
        tabelaPanel.setBorder(BorderFactory.createTitledBorder("Lista de Avaliações"));
        tabelaPanel.setMaximumSize(new Dimension(980, 300));

        String[] colunas = {"ID", "Nota", "Quadra", "Avaliador", "Comentário", "Data"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaAvaliacoes = new JTable(tableModel);
        tabelaAvaliacoes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaAvaliacoes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selecionarAvaliacaoDaTabela();
            }
        });

        JScrollPane scrollTabela = new JScrollPane(tabelaAvaliacoes);
        scrollTabela.setPreferredSize(new Dimension(960, 250));
        tabelaPanel.add(scrollTabela, BorderLayout.CENTER);

        mainPanel.add(tabelaPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));


        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBorder(BorderFactory.createTitledBorder("Mensagens"));
        outputPanel.setMaximumSize(new Dimension(980, 150));

        outputArea = new JTextArea(5, 20);
        outputArea.setEditable(false);
        outputArea.setBackground(new Color(240, 240, 240));
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputPanel.add(outputScroll, BorderLayout.CENTER);

        mainPanel.add(outputPanel);

        btnSalvar.addActionListener(this::salvarAvaliacao);
        btnListar.addActionListener(e -> carregarAvaliacoes());
        btnBuscar.addActionListener(this::buscarAvaliacao);
        btnBuscarQuadra.addActionListener(this::buscarPorQuadra);
        btnAtualizar.addActionListener(this::atualizarAvaliacao);
        btnDeletar.addActionListener(this::deletarAvaliacao);
        btnEstatisticas.addActionListener(this::exibirEstatisticas);
        btnLimpar.addActionListener(e -> limparCampos());

        JScrollPane mainScroll = new JScrollPane(mainPanel);
        mainScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(mainScroll);
    }

    private void salvarAvaliacao(ActionEvent e) {
        try {

            if (avaliadorIdField.getText().trim().isEmpty() || 
                quadraIdField.getText().trim().isEmpty() || 
                notaField.getText().trim().isEmpty()) {
                Util.error("Preencha todos os campos obrigatórios!");
                return;
            }

            Long avaliadorId = Long.parseLong(avaliadorIdField.getText().trim());
            Long quadraId = Long.parseLong(quadraIdField.getText().trim());
            int nota = Integer.parseInt(notaField.getText().trim());
            String comentario = comentarioArea.getText().trim();

            if (nota < 1 || nota > 10) {
                Util.error("A nota deve ser entre 1 e 10!");
                return;
            }

            Usuario avaliador = usuarioDAO.buscarPorId(avaliadorId);
            if (avaliador == null) {
                Util.error("Avaliador não encontrado!");
                return;
            }

            Quadra quadra = quadraDAO.buscarPorId(quadraId);
            if (quadra == null) {
                Util.error("Quadra não encontrada!");
                return;
            }


            System.out.println("=== DEBUG AVALIACAO ===");
            System.out.println("Avaliador: " + avaliador.getNome() + " | Email: " + avaliador.getEmail());
            System.out.println("Quadra: " + quadra.getNome() + " | Endereço: " + quadra.getEndereco());
            System.out.println("Nota: " + nota);
            System.out.println("Comentário: " + (comentario.isEmpty() ? "null" : comentario));
            
            boolean avaliadorValido = avaliador.validar();
            boolean quadraValida = quadra.validar();
            
            System.out.println("Avaliador válido: " + avaliadorValido);
            System.out.println("Quadra válida: " + quadraValida);
            
            if (!avaliadorValido) {
                System.out.println("ERRO: Avaliador não passou na validação!");
            }
            if (!quadraValida) {
                System.out.println("ERRO: Quadra não passou na validação!");
            }

  
            Avaliacao avaliacao = new Avaliacao(null, avaliador, quadra, nota, 
                comentario.isEmpty() ? null : comentario);


            boolean dadosValidos = avaliador != null && quadra != null && nota >= 1 && nota <= 10;
            
            System.out.println("Dados válidos (simplificado): " + dadosValidos);
            System.out.println("=========================");

            if (!dadosValidos) {
                Util.error("Dados da avaliação inválidos! Verifique o console para detalhes.");
                return;
            }

            try {
                avaliacaoDAO.salvar(avaliacao);
                Util.info("✅ Avaliação salva com sucesso! ID: " + avaliacao.getId());
                limparCampos();
                carregarAvaliacoes();
            } catch (SQLException ex) {
                criarAvaliacaoEmergencia(avaliador, quadra, nota, comentario);
            }

        } catch (NumberFormatException ex) {
            Util.error("Por favor, insira números válidos nos campos ID e Nota!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            Util.error("❌ Erro ao salvar avaliação: " + ex.getMessage());
        }
    }

    private void criarAvaliacaoEmergencia(Usuario avaliador, Quadra quadra, int nota, String comentario) {
        try {
            String sql = "INSERT INTO Avaliacao (avaliador_id, quadra_id, nota, comentario, data) VALUES (?, ?, ?, ?, NOW())";
            
            try (Connection conn = ConnectionFactory.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                
                stmt.setLong(1, avaliador.getId());
                stmt.setLong(2, quadra.getId());
                stmt.setInt(3, nota);
                
                if (comentario != null && !comentario.isEmpty()) {
                    stmt.setString(4, comentario);
                } else {
                    stmt.setNull(4, Types.VARCHAR);
                }
                
                stmt.executeUpdate();
                
                try (ResultSet gk = stmt.getGeneratedKeys()) {
                    if (gk.next()) {
                        Long novoId = gk.getLong(1);
                        Util.info("✅ Avaliação salva com sucesso! ID: " + novoId);
                        limparCampos();
                        carregarAvaliacoes();
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            Util.error("❌ Erro crítico ao salvar avaliação: " + ex.getMessage());
        }
    }

    private void buscarAvaliacao(ActionEvent e) {
        try {
            if (idField.getText().trim().isEmpty()) {
                Util.error("Digite um ID para buscar!");
                return;
            }

            Long id = Long.parseLong(idField.getText().trim());
            Avaliacao avaliacao = avaliacaoDAO.buscarPorId(id);
            
            if (avaliacao != null) {
                preencherCampos(avaliacao);
                outputArea.setText(avaliacao.exibirDetalhes());
                Util.info("Avaliação encontrada!");
            } else {
                Util.error("❌ Avaliação não encontrada!");
            }
        } catch (NumberFormatException ex) {
            Util.error("Por favor, insira um ID válido!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            Util.error("❌ Erro ao buscar avaliação: " + ex.getMessage());
        }
    }

    private void buscarPorQuadra(ActionEvent e) {
        try {
            String input = JOptionPane.showInputDialog(this, 
                "Digite o ID da quadra:", "Buscar por Quadra", JOptionPane.QUESTION_MESSAGE);
            
            if (input == null || input.trim().isEmpty()) return;

            Long quadraId = Long.parseLong(input.trim());
            Quadra quadra = quadraDAO.buscarPorId(quadraId);
            if (quadra == null) {
                Util.error("❌ Quadra não encontrada!");
                return;
            }

            List<Avaliacao> avaliacoes = avaliacaoDAO.listarPorQuadra(quadraId);
            tableModel.setRowCount(0);
            
            if (avaliacoes.isEmpty()) {
                outputArea.setText("Nenhuma avaliação encontrada para a quadra: " + quadra.getNome());
                Util.info("Nenhuma avaliação encontrada para esta quadra.");
                return;
            }

            for (Avaliacao a : avaliacoes) {
                adicionarAvaliacaoNaTabela(a);
            }
            
            outputArea.setText("Encontradas " + avaliacoes.size() + " avaliações para a quadra: " + quadra.getNome());
            Util.info("Carregadas " + avaliacoes.size() + " avaliações da quadra: " + quadra.getNome());

        } catch (NumberFormatException ex) {
            Util.error("Por favor, insira um ID válido!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            Util.error("❌ Erro ao buscar avaliações: " + ex.getMessage());
        }
    }

    private void atualizarAvaliacao(ActionEvent e) {
        try {
            if (idField.getText().trim().isEmpty()) {
                Util.error("Selecione uma avaliação para atualizar!");
                return;
            }

            Long id = Long.parseLong(idField.getText().trim());
            int nota = Integer.parseInt(notaField.getText().trim());
            String comentario = comentarioArea.getText().trim();

            if (nota < 1 || nota > 10) {
                Util.error("A nota deve ser entre 1 e 10!");
                return;
            }

            Avaliacao avaliacao = avaliacaoDAO.buscarPorId(id);
            if (avaliacao == null) {
                Util.error("Avaliação não encontrada!");
                return;
            }

            avaliacao.setNota(nota);
            avaliacao.setComentario(comentario.isEmpty() ? null : comentario);

            if (!avaliacao.validar()) {
                Util.error("Dados da avaliação inválidos!");
                return;
            }

            avaliacaoDAO.atualizar(avaliacao);
            Util.info("✅ Avaliação atualizada com sucesso!");
            carregarAvaliacoes();

        } catch (NumberFormatException ex) {
            Util.error("Por favor, insira números válidos!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            Util.error("❌ Erro ao atualizar avaliação: " + ex.getMessage());
        }
    }

    private void deletarAvaliacao(ActionEvent e) {
        try {
            if (idField.getText().trim().isEmpty()) {
                Util.error("Selecione uma avaliação para deletar!");
                return;
            }

            Long id = Long.parseLong(idField.getText().trim());
            Avaliacao avaliacao = avaliacaoDAO.buscarPorId(id);
            
            if (avaliacao == null) {
                Util.error("Avaliação não encontrada!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja deletar esta avaliação?\n\n" +
                avaliacao.exibirDetalhes(),
                "Confirmar Deleção", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                avaliacaoDAO.deletar(id);
                Util.info("✅ Avaliação deletada com sucesso!");
                limparCampos();
                carregarAvaliacoes();
            }

        } catch (NumberFormatException ex) {
            Util.error("Por favor, insira um ID válido!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            Util.error("❌ Erro ao deletar avaliação: " + ex.getMessage());
        }
    }

    private void exibirEstatisticas(ActionEvent e) {
        try {
            String input = JOptionPane.showInputDialog(this, 
                "Digite o ID da quadra para ver estatísticas:", "Estatísticas", JOptionPane.QUESTION_MESSAGE);
            
            if (input == null || input.trim().isEmpty()) return;

            Long quadraId = Long.parseLong(input.trim());
            Quadra quadra = quadraDAO.buscarPorId(quadraId);
            if (quadra == null) {
                Util.error("❌ Quadra não encontrada!");
                return;
            }

            double media = avaliacaoDAO.calcularMediaQuadra(quadraId);
            int total = avaliacaoDAO.contarAvaliacoesPorQuadra(quadraId);

            StringBuilder estatisticas = new StringBuilder();
            estatisticas.append("=== ESTATÍSTICAS DA QUADRA ===\n\n");
            estatisticas.append("Quadra: ").append(quadra.getNome()).append("\n");
            estatisticas.append("Total de avaliações: ").append(total).append("\n");
            estatisticas.append(String.format("Nota média: %.1f/10\n", media));
            estatisticas.append("Classificação: ");

            if (media >= 9) estatisticas.append(" Excelente");
            else if (media >= 7) estatisticas.append(" Boa");
            else if (media >= 5) estatisticas.append(" Regular");
            else if (media >= 3) estatisticas.append(" Ruim");
            else estatisticas.append(" Péssima");
            
            estatisticas.append("\n\n");

            if (total > 0) {
                List<Avaliacao> avaliacoes = avaliacaoDAO.listarPorQuadra(quadraId);
                int positivas = 0, negativas = 0;
                for (Avaliacao a : avaliacoes) {
                    if (a.isPositiva()) positivas++;
                    if (a.isCritica()) negativas++;
                }
                
                estatisticas.append(String.format("Avaliações positivas (≥7): %d (%.1f%%)\n", 
                    positivas, (positivas * 100.0 / total)));
                estatisticas.append(String.format("Avaliações críticas (≤3): %d (%.1f%%)\n", 
                    negativas, (negativas * 100.0 / total)));
            }

            outputArea.setText(estatisticas.toString());
            Util.info("Estatísticas carregadas para: " + quadra.getNome());

        } catch (NumberFormatException ex) {
            Util.error("Por favor, insira um ID válido!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            Util.error("❌ Erro ao calcular estatísticas: " + ex.getMessage());
        }
    }

    private void carregarAvaliacoes() {
        try {
            List<Avaliacao> avaliacoes = avaliacaoDAO.listarTodas();
            tableModel.setRowCount(0);
            
            for (Avaliacao a : avaliacoes) {
                adicionarAvaliacaoNaTabela(a);
            }
            
            outputArea.setText("Carregadas " + avaliacoes.size() + " avaliações.");
            Util.info("✅ " + avaliacoes.size() + " avaliações carregadas.");

        } catch (SQLException ex) {
            ex.printStackTrace();
            Util.error("❌ Erro ao carregar avaliações: " + ex.getMessage());
        }
    }

    private void adicionarAvaliacaoNaTabela(Avaliacao avaliacao) {
        String comentarioResumido = avaliacao.getComentarioResumido();
        String dataFormatada = new java.text.SimpleDateFormat("dd/MM/yyyy")
            .format(avaliacao.getData());
        
        tableModel.addRow(new Object[]{
            avaliacao.getId(),
            avaliacao.getNota() + "/10",
            avaliacao.getQuadra().getNome(),
            avaliacao.getAvaliador().getNome(),
            comentarioResumido,
            dataFormatada
        });
    }

    private void selecionarAvaliacaoDaTabela() {
        int selectedRow = tabelaAvaliacoes.getSelectedRow();
        if (selectedRow >= 0) {
            Long id = (Long) tableModel.getValueAt(selectedRow, 0);
            try {
                Avaliacao avaliacao = avaliacaoDAO.buscarPorId(id);
                if (avaliacao != null) {
                    preencherCampos(avaliacao);
                    outputArea.setText(avaliacao.exibirDetalhes());
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                Util.error("❌ Erro ao carregar avaliação selecionada!");
            }
        }
    }

    private void preencherCampos(Avaliacao avaliacao) {
        idField.setText(String.valueOf(avaliacao.getId()));
        avaliadorIdField.setText(String.valueOf(avaliacao.getAvaliador().getId()));
        quadraIdField.setText(String.valueOf(avaliacao.getQuadra().getId()));
        notaField.setText(String.valueOf(avaliacao.getNota()));
        comentarioArea.setText(avaliacao.getComentario() != null ? avaliacao.getComentario() : "");
    }

    private void limparCampos() {
        idField.setText("");
        avaliadorIdField.setText("");
        quadraIdField.setText("");
        notaField.setText("");
        comentarioArea.setText("");
        outputArea.setText("");
        tabelaAvaliacoes.clearSelection();
        Util.info("Campos limpos!");
    }
}