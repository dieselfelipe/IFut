package app;

import model.Partida;
import model.Usuario;
import persistencia.PartidaDAO;
import persistencia.UsuarioDAO;
import app.Util;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class PartidaView extends JFrame {

    private JTextField idField, dataHoraField, localField, criadorIdField, jogadorIdField;
    private JTextArea output;
    private PartidaDAO partidaDAO = new PartidaDAO();
    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public PartidaView() {
        setTitle("Gerenciar Partidas");
        setSize(600, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // entrada
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Dados da Partida"));

        idField = new JTextField();
        dataHoraField = new JTextField();
        localField = new JTextField();
        criadorIdField = new JTextField();
        jogadorIdField = new JTextField();

        inputPanel.add(new JLabel("ID:"));
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Data/Hora (yyyy-MM-dd HH:mm):"));
        inputPanel.add(dataHoraField);
        inputPanel.add(new JLabel("Local:"));
        inputPanel.add(localField);
        inputPanel.add(new JLabel("ID Criador:"));
        inputPanel.add(criadorIdField);
        inputPanel.add(new JLabel("ID Jogador (p/ adicionar):"));
        inputPanel.add(jogadorIdField);

        add(inputPanel, BorderLayout.NORTH);

        // botão
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton salvar = new JButton("Salvar");
        JButton listar = new JButton("Listar");
        JButton buscar = new JButton("Buscar");
        JButton atualizar = new JButton("Atualizar");
        JButton deletar = new JButton("Deletar");
        JButton addJogador = new JButton("Adicionar Jogador");
        JButton rmvJogador = new JButton("Remover Jogador");

        buttonPanel.add(salvar);
        buttonPanel.add(listar);
        buttonPanel.add(buscar);
        buttonPanel.add(atualizar);
        buttonPanel.add(deletar);
        buttonPanel.add(addJogador);
        buttonPanel.add(rmvJogador);

        add(buttonPanel, BorderLayout.CENTER);

        // output
        output = new JTextArea();
        output.setEditable(false);
        add(new JScrollPane(output), BorderLayout.SOUTH);

        // coisinha
        salvar.addActionListener(this::salvar);
        listar.addActionListener(this::listar);
        buscar.addActionListener(this::buscar);
        atualizar.addActionListener(this::atualizar);
        deletar.addActionListener(this::deletar);
        addJogador.addActionListener(this::adicionarJogador);
        rmvJogador.addActionListener(this::removerJogador);
    }

    private void salvar(ActionEvent e) {
        try {
            if (Util.getUsuarioLogado() == null) {
                output.setText("Erro: é necessário estar logado para criar uma partida.");
                return;
            }
            Usuario criador = Util.getUsuarioLogado();
            Date data = sdf.parse(dataHoraField.getText());
            Partida p = new Partida(null, data, localField.getText(), criador);
            p.setStatus(true);
            partidaDAO.salvar(p);
            output.setText("Partida salva com ID: " + p.getId());
        } catch (Exception ex) {
            output.setText("Erro ao salvar: " + ex.getMessage());
        }
    } 

    private void listar(ActionEvent e) {
        try {
            List<Partida> partidas = partidaDAO.listar();
            output.setText("=== PARTIDAS ===\n");
            for (Partida p : partidas) {
                output.append(p.getId() + " - " + p.getLocal() + " (" +
                        sdf.format(p.getDataHora()) + ")\n");
            }
        } catch (SQLException ex) {
            output.setText("Erro ao listar: " + ex.getMessage());
        }
    }

    private void buscar(ActionEvent e) {
        try {
            Partida p = partidaDAO.buscarPorId(Long.parseLong(idField.getText()));
            if (p != null) {
                dataHoraField.setText(sdf.format(p.getDataHora()));
                localField.setText(p.getLocal());
                criadorIdField.setText(String.valueOf(p.getCriador().getId()));

                output.setText("Partida encontrada!\nJogadores:\n");
                if (p.getJogadores() != null && !p.getJogadores().isEmpty()) {
                    for (Usuario u : p.getJogadores()) {
                        output.append(" - " + u.getId() + ": " + u.getNome() + "\n");
                    }
                } else {
                    output.append("(sem jogadores)\n");
                }
            } else output.setText("Partida não encontrada!");
        } catch (Exception ex) {
            output.setText("Erro ao buscar: " + ex.getMessage());
        }
    }

    private void atualizar(ActionEvent e) {
        try {
            if (Util.getUsuarioLogado() == null) {
                output.setText("Erro: é necessário estar logado para atualizar partida.");
                return;
            }
            Long id = Long.parseLong(idField.getText());
            Partida existente = partidaDAO.buscarPorId(id);
            if (existente == null) { output.setText("Partida não encontrada!"); return; }
            if (!existente.getCriador().getId().equals(Util.getUsuarioLogado().getId())) {
                output.setText("Erro: apenas o criador da partida pode atualizá-la.");
                return;
            }
            Usuario criador = Util.getUsuarioLogado();
            Date data = sdf.parse(dataHoraField.getText());
            Partida p = new Partida(id, data, localField.getText(), criador);
            p.setStatus(true);
            partidaDAO.atualizar(p);
            output.setText("Partida atualizada com sucesso!");
        } catch (Exception ex) {
            output.setText("Erro ao atualizar: " + ex.getMessage());
        }
    } 
    
    private void deletar(ActionEvent e) {
        try {
            if (Util.getUsuarioLogado() == null) {
                output.setText("Erro: é necessário estar logado para deletar partida.");
                return;
            }
            Long id = Long.parseLong(idField.getText());
            Partida p = partidaDAO.buscarPorId(id);
            if (p == null) { output.setText("Partida não encontrada!"); return; }
            if (!p.getCriador().getId().equals(Util.getUsuarioLogado().getId())) {
                output.setText("Erro: apenas o criador da partida pode deletá-la.");
                return;
            }
            partidaDAO.deletar(id);
            output.setText("Partida deletada!");
        } catch (Exception ex) {
            output.setText("Erro ao deletar: " + ex.getMessage());
        }
    } 

    private void adicionarJogador(ActionEvent e) {
        try {
            Long partidaId = Long.parseLong(idField.getText());
            Long jogadorId = Long.parseLong(jogadorIdField.getText());
            partidaDAO.adicionarJogador(partidaId, jogadorId);
            output.setText("Jogador " + jogadorId + " adicionado à partida " + partidaId);
        } catch (Exception ex) {
            output.setText("Erro ao adicionar jogador: " + ex.getMessage());
        }
    }

    private void removerJogador(ActionEvent e) {
        try {
            Long partidaId = Long.parseLong(idField.getText());
            Long jogadorId = Long.parseLong(jogadorIdField.getText());
            partidaDAO.removerJogador(partidaId, jogadorId);
            output.setText("Jogador " + jogadorId + " removido da partida " + partidaId);
        } catch (Exception ex) {
            output.setText("Erro ao remover jogador: " + ex.getMessage());
        }
    }
}