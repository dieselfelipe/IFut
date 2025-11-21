package app;

import model.Quadra;
import model.Usuario;
import persistencia.QuadraDAO;
import persistencia.UsuarioDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;

public class QuadraView extends JFrame {

    private JTextField idField, nomeField, enderecoField, precoField, criadorIdField;
    private JTextArea output;
    private QuadraDAO quadraDAO = new QuadraDAO();
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public QuadraView() {
        setTitle("Gerenciar Quadras");
        setSize(600, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Painel de entrada
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Dados da Quadra"));

        idField = new JTextField();
        nomeField = new JTextField();
        enderecoField = new JTextField();
        precoField = new JTextField();
        criadorIdField = new JTextField();

        inputPanel.add(new JLabel("ID:"));
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Nome:"));
        inputPanel.add(nomeField);
        inputPanel.add(new JLabel("Endereço:"));
        inputPanel.add(enderecoField);
        inputPanel.add(new JLabel("Preço/hora:"));
        inputPanel.add(precoField);
        inputPanel.add(new JLabel("ID Criador:"));
        inputPanel.add(criadorIdField);

        add(inputPanel, BorderLayout.NORTH);

        // Painel de botões
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton salvar = new JButton("Salvar");
        JButton listar = new JButton("Listar");
        JButton buscar = new JButton("Buscar");
        JButton atualizar = new JButton("Atualizar");
        JButton deletar = new JButton("Deletar");

        buttonPanel.add(salvar);
        buttonPanel.add(listar);
        buttonPanel.add(buscar);
        buttonPanel.add(atualizar);
        buttonPanel.add(deletar);

        add(buttonPanel, BorderLayout.CENTER);

        // Área de output
        output = new JTextArea();
        output.setEditable(false);
        add(new JScrollPane(output), BorderLayout.SOUTH);

        // Eventos
        salvar.addActionListener(this::salvar);
        listar.addActionListener(this::listar);
        buscar.addActionListener(this::buscar);
        atualizar.addActionListener(this::atualizar);
        deletar.addActionListener(this::deletar);
    }

    private void salvar(ActionEvent e) {
        try {
            if (Util.getUsuarioLogado() == null) {
                output.setText("Erro: é necessário estar logado para criar uma quadra.");
                return;
            }
            Usuario criador = Util.getUsuarioLogado();
            Quadra q = new Quadra(null, nomeField.getText(), enderecoField.getText(), 
                Double.parseDouble(precoField.getText()), criador);
            quadraDAO.salvar(q);
            output.setText("Quadra salva com ID: " + q.getId());
        } catch (Exception ex) {
            output.setText("Erro ao salvar: " + ex.getMessage());
        }
    }

    private void listar(ActionEvent e) {
        try {
            List<Quadra> quadras = quadraDAO.listar();
            output.setText("=== QUADRAS ===\n");
            for (Quadra q : quadras) {
                String criadorInfo = q.getCriador() != null ? 
                    " - Criador: " + q.getCriador().getNome() : "";
                output.append(q.getId() + " - " + q.getNome() + " (" + q.getEndereco() + 
                    ") - R$ " + q.getPrecoHora() + criadorInfo + "\n");
            }
        } catch (SQLException ex) {
            output.setText("Erro ao listar: " + ex.getMessage());
        }
    }

    private void buscar(ActionEvent e) {
        try {
            Quadra q = quadraDAO.buscarPorId(Long.parseLong(idField.getText()));
            if (q != null) {
                nomeField.setText(q.getNome());
                enderecoField.setText(q.getEndereco());
                precoField.setText(String.valueOf(q.getPrecoHora()));
                if (q.getCriador() != null) {
                    criadorIdField.setText(String.valueOf(q.getCriador().getId()));
                }
                output.setText("Quadra encontrada!");
            } else {
                output.setText("Quadra não encontrada!");
            }
        } catch (Exception ex) {
            output.setText("Erro ao buscar: " + ex.getMessage());
        }
    }

    private void atualizar(ActionEvent e) {
        try {
            if (Util.getUsuarioLogado() == null) {
                output.setText("Erro: é necessário estar logado para atualizar quadra.");
                return;
            }
            Long id = Long.parseLong(idField.getText());
            Quadra existente = quadraDAO.buscarPorId(id);
            if (existente == null) { 
                output.setText("Quadra não encontrada!"); 
                return; 
            }
            if (!existente.getCriador().getId().equals(Util.getUsuarioLogado().getId())) {
                output.setText("Erro: apenas o criador da quadra pode atualizá-la.");
                return;
            }
            Usuario criador = Util.getUsuarioLogado();
            Quadra q = new Quadra(id, nomeField.getText(), enderecoField.getText(), 
                Double.parseDouble(precoField.getText()), criador);
            quadraDAO.atualizar(q);
            output.setText("Quadra atualizada com sucesso!");
        } catch (Exception ex) {
            output.setText("Erro ao atualizar: " + ex.getMessage());
        }
    }

    private void deletar(ActionEvent e) {
        try {
            if (Util.getUsuarioLogado() == null) {
                output.setText("Erro: é necessário estar logado para deletar quadra.");
                return;
            }
            Long id = Long.parseLong(idField.getText());
            Quadra q = quadraDAO.buscarPorId(id);
            if (q == null) { 
                output.setText("Quadra não encontrada!"); 
                return; 
            }
            if (!q.getCriador().getId().equals(Util.getUsuarioLogado().getId())) {
                output.setText("Erro: apenas o criador da quadra pode deletá-la.");
                return;
            }
            quadraDAO.deletar(id);
            output.setText("Quadra deletada!");
        } catch (Exception ex) {
            output.setText("Erro ao deletar: " + ex.getMessage());
        }
    }
}