package app;

import model.Usuario;
import persistencia.UsuarioDAO;
import app.Util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;

public class UsuarioView extends JFrame {
    private JTextField idField, nomeField, emailField, senhaField;
    private JTextArea output;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public UsuarioView() {
        setTitle("Gerenciar Usuários");
        setSize(500, 450);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Dados do Usuário"));

        idField = new JTextField();
        nomeField = new JTextField();
        emailField = new JTextField();
        senhaField = new JTextField();

        inputPanel.add(new JLabel("ID:"));
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Nome:"));
        inputPanel.add(nomeField);
        inputPanel.add(new JLabel("Email:"));
        inputPanel.add(emailField);
        inputPanel.add(new JLabel("Senha:"));
        inputPanel.add(senhaField);

        add(inputPanel, BorderLayout.NORTH);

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

        output = new JTextArea();
        output.setEditable(false);
        add(new JScrollPane(output), BorderLayout.SOUTH);

        salvar.addActionListener(this::salvar);
        listar.addActionListener(this::listar);
        buscar.addActionListener(this::buscar);
        atualizar.addActionListener(this::atualizar);
        deletar.addActionListener(this::deletar);
    }

    private void salvar(ActionEvent e) {
        try {
            Usuario u = new Usuario(null, nomeField.getText(), emailField.getText(), senhaField.getText());
            usuarioDAO.salvar(u);
            output.setText("Usuário salvo com ID: " + u.getId());
        } catch (SQLException ex) {
            output.setText("Erro: " + ex.getMessage());
        }
    }

    private void listar(ActionEvent e) {
        try {
            if (Util.getUsuarioLogado() == null) {
                output.setText("Erro: é necessário estar logado para listar usuários.");
                return;
            }
            
            List<Usuario> usuarios = usuarioDAO.listar();
            output.setText("=== USUÁRIOS ===\n");
            for (Usuario u : usuarios) {
             
                output.append(u.getId() + " - " + u.getNome() + " - " + u.getEmail());
                
         
                if (u.getId().equals(Util.getUsuarioLogado().getId())) {
                    output.append(" - Senha: " + u.getSenha());
                }
                output.append("\n");
            }
        } catch (SQLException ex) {
            output.setText("Erro ao listar: " + ex.getMessage());
        }
    }

    private void buscar(ActionEvent e) {
        try {
            if (Util.getUsuarioLogado() == null) {
                output.setText("Erro: é necessário estar logado para buscar usuário.");
                return;
            }
            
            Long idBuscado = Long.parseLong(idField.getText());
            

            if (!idBuscado.equals(Util.getUsuarioLogado().getId())) {
                output.setText("Erro: você só pode buscar informações do seu próprio usuário.");
                return;
            }
            
            Usuario u = usuarioDAO.buscarPorId(idBuscado);
            if (u != null) {
                nomeField.setText(u.getNome());
                emailField.setText(u.getEmail());
                senhaField.setText(u.getSenha());
                output.setText("Usuário encontrado!");
            } else {
                output.setText("Usuário não encontrado!");
            }
        } catch (Exception ex) {
            output.setText("Erro ao buscar: " + ex.getMessage());
        }
    }

    private void atualizar(ActionEvent e) {
        try {
            if (Util.getUsuarioLogado() == null) {
                output.setText("Erro: é necessário estar logado para atualizar usuário.");
                return;
            }
            Long id = Long.parseLong(idField.getText());
            if (!id.equals(Util.getUsuarioLogado().getId())) {
                output.setText("Erro: você só pode atualizar o seu próprio usuário.");
                return;
            }
            Usuario u = new Usuario(id, nomeField.getText(), emailField.getText(), senhaField.getText());
            usuarioDAO.atualizar(u);
            Util.setUsuarioLogado(u);
            output.setText("Usuário atualizado com sucesso!");
        } catch (Exception ex) {
            output.setText("Erro ao atualizar: " + ex.getMessage());
        }
    } 

    private void deletar(ActionEvent e) {
        try {
            if (Util.getUsuarioLogado() == null) {
                output.setText("Erro: é necessário estar logado para deletar usuário.");
                return;
            }
            Long id = Long.parseLong(idField.getText());
            if (!id.equals(Util.getUsuarioLogado().getId())) {
                output.setText("Erro: você só pode deletar o seu próprio usuário.");
                return;
            }
            usuarioDAO.deletar(id);
            Util.setUsuarioLogado(null);
            output.setText("Usuário deletado com sucesso!");
        } catch (Exception ex) {
            output.setText("Erro ao deletar: " + ex.getMessage());
        }
    }
}