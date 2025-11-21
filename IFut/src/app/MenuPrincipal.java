package app;

import javax.swing.*;
import java.awt.*;


public class MenuPrincipal extends JFrame {

    public MenuPrincipal() {
        setTitle("IFut - Sistema de Quadras e Partidas");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1, 10, 10));
       
        
        JButton usuarioBtn = new JButton("Gerenciar Usuários");
        JButton quadraBtn = new JButton("Gerenciar Quadras");
        JButton partidaBtn = new JButton("Gerenciar Partidas");
        JButton avaliacaoBtn = new JButton("Gerenciar Comentários");
        JButton sairBtn = new JButton("Sair");

        add(usuarioBtn);
        add(quadraBtn);
        add(partidaBtn);
        add(avaliacaoBtn);
        add(sairBtn);

        usuarioBtn.addActionListener(e -> new UsuarioView().setVisible(true));
        quadraBtn.addActionListener(e -> new QuadraView().setVisible(true));
        partidaBtn.addActionListener(e -> new PartidaView().setVisible(true));
        avaliacaoBtn.addActionListener(e -> new AvaliacaoView().setVisible(true));
        sairBtn.addActionListener(e -> System.exit(0));
    }
}