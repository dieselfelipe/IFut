package app;

import persistencia.UsuarioDAO;
import model.Usuario;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField senhaField;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public LoginFrame() {
        setTitle("IFut - Login");
        setSize(360, 220);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel p = new JPanel();
        p.setLayout(null);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(20, 20, 80, 25);
        p.add(lblEmail);

        emailField = new JTextField();
        emailField.setBounds(100, 20, 220, 25);
        p.add(emailField);

        JLabel lblSenha = new JLabel("Senha:");
        lblSenha.setBounds(20, 60, 80, 25);
        p.add(lblSenha);

        senhaField = new JPasswordField();
        senhaField.setBounds(100, 60, 220, 25);
        p.add(senhaField);

        JButton loginBtn = new JButton("Entrar");
        loginBtn.setBounds(100, 100, 100, 30);
        p.add(loginBtn);

        JButton registerBtn = new JButton("Registrar");
        registerBtn.setBounds(220, 100, 100, 30);
        p.add(registerBtn);

        loginBtn.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> openRegister());

        getContentPane().add(p);
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String senha = new String(senhaField.getPassword());

        if (email.isEmpty() || senha.isEmpty()) {
            Util.error("Preencha email e senha.");
            return;
        }

        try {
            Usuario u = usuarioDAO.buscarPorEmailSenha(email, senha);
            if (u != null) {
                // guarda o usuário logado e abre o menu
                Util.setUsuarioLogado(u);
                Util.info("Login realizado com sucesso!");
                SwingUtilities.invokeLater(() -> new MenuPrincipal().setVisible(true));
                dispose();
            } else {
                Util.error("Email ou senha incorretos.");
            }
        } catch (Exception ex) {
            ex.printStackTrace(); Util.error("Erro ao autenticar: " + ex.getMessage());
        }
    }

    private void openRegister() {
        RegisterDialog rd = new RegisterDialog(this);
        rd.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}