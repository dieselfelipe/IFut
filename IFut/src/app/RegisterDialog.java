package app;

import persistencia.UsuarioDAO;
import model.Usuario;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class RegisterDialog extends JDialog {

    private JTextField nomeField;
    private JTextField emailField;
    private JPasswordField senhaField;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public RegisterDialog(Window owner) {
        super(owner, "Registrar Usuário", ModalityType.APPLICATION_MODAL);
        setSize(420, 240);
        setLocationRelativeTo(owner);
        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Nome:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        nomeField = new JTextField(20);
        panel.add(nomeField, c);

        c.gridx = 0; c.gridy++;
        c.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Email:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        emailField = new JTextField(20);
        panel.add(emailField, c);

        c.gridx = 0; c.gridy++;
        c.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Senha:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        senhaField = new JPasswordField(20);
        panel.add(senhaField, c);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panel, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton btnRegister = new JButton("Registrar");
        JButton btnCancelar = new JButton("Cancelar");
        buttons.add(btnRegister);
        buttons.add(btnCancelar);
        getContentPane().add(buttons, BorderLayout.SOUTH);

        btnRegister.addActionListener(e -> doRegister());
        btnCancelar.addActionListener(e -> dispose());
    }

    private void doRegister() {
        String nome = nomeField.getText().trim();
        String email = emailField.getText().trim();
        String senha = new String(senhaField.getPassword());

        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
            Util.error("Preencha todos os campos.");
            return;
        }

        try {
            Usuario u = new Usuario(null, nome, email, senha);
            usuarioDAO.salvar(u);
            Util.info("Usuário registrado com sucesso!");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            Util.error("Erro ao registrar: " + ex.getMessage());
        }
    }
}