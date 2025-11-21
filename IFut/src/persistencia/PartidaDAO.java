package persistencia;

import model.Partida;
import model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PartidaDAO {

    public void salvar(Partida partida) throws SQLException {
        String sql = "INSERT INTO Partida (dataHora, local, criador_id, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setTimestamp(1, new Timestamp(partida.getDataHora().getTime()));
            stmt.setString(2, partida.getLocal());
            stmt.setLong(3, partida.getCriador().getId());
            stmt.setBoolean(4, partida.isStatus());
            stmt.executeUpdate();
            try (ResultSet gk = stmt.getGeneratedKeys()) {
                if (gk.next()) partida.setId(gk.getLong(1));
            }
        }

    
        if (partida.getJogadores() != null) {
            for (Usuario u : partida.getJogadores()) {
                adicionarJogador(partida.getId(), u.getId());
            }
        }
    }

    public Partida buscarPorId(Long id) throws SQLException {
        String sql = "SELECT * FROM Partida WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Partida p = new Partida(rs.getLong("id"),
                                            new Date(rs.getTimestamp("dataHora").getTime()),
                                            rs.getString("local"),
                                            null);
                    p.setStatus(rs.getBoolean("status"));

                   
                    Long criadorId = rs.getLong("criador_id");
                    UsuarioDAO udao = new UsuarioDAO();
                    p.setCriador(udao.buscarPorId(criadorId));

                 
                    p.setJogadores(listarJogadoresDePartida(id));
                    return p;
                } else return null;
            }
        }
    }

    public List<Partida> listar() throws SQLException {
        List<Partida> list = new ArrayList<>();
        String sql = "SELECT * FROM Partida";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Partida p = new Partida(rs.getLong("id"),
                                        new Date(rs.getTimestamp("dataHora").getTime()),
                                        rs.getString("local"),
                                        null);
                p.setStatus(rs.getBoolean("status"));
                list.add(p);
            }
        }
        return list;
    }

    public void atualizar(Partida partida) throws SQLException {
        String sql = "UPDATE Partida SET dataHora = ?, local = ?, criador_id = ?, status = ? WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, new Timestamp(partida.getDataHora().getTime()));
            stmt.setString(2, partida.getLocal());
            stmt.setLong(3, partida.getCriador().getId());
            stmt.setBoolean(4, partida.isStatus());
            stmt.setLong(5, partida.getId());
            stmt.executeUpdate();
        }
    }

    public void deletar(Long id) throws SQLException {
        String sql = "DELETE FROM Partida WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

  
    public void adicionarJogador(Long partidaId, Long usuarioId) throws SQLException {
        String sql = "INSERT IGNORE INTO Partida_Jogador (partida_id, usuario_id) VALUES (?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, partidaId);
            stmt.setLong(2, usuarioId);
            stmt.executeUpdate();
        }
    }

    public void removerJogador(Long partidaId, Long usuarioId) throws SQLException {
        String sql = "DELETE FROM Partida_Jogador WHERE partida_id = ? AND usuario_id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, partidaId);
            stmt.setLong(2, usuarioId);
            stmt.executeUpdate();
        }
    }

    public List<Usuario> listarJogadoresDePartida(Long partidaId) throws SQLException {
        List<Usuario> jogadores = new ArrayList<>();
        String sql = "SELECT u.* FROM Usuario u JOIN Partida_Jogador pj ON u.id = pj.usuario_id WHERE pj.partida_id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, partidaId);
            try (ResultSet rs = stmt.executeQuery()) {
                UsuarioDAO udao = new UsuarioDAO();
                while (rs.next()) {
                    jogadores.add(new Usuario(rs.getLong("id"),
                                              rs.getString("nome"),
                                              rs.getString("email"),
                                              rs.getString("senha")));
                }
            }
        }
        return jogadores;
    }

    public List<Partida> listarPorUsuario(Long usuarioId) throws SQLException {
        List<Partida> list = new ArrayList<>();
        String sql = "SELECT p.* FROM Partida p JOIN Partida_Jogador pj ON p.id = pj.partida_id WHERE pj.usuario_id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Partida p = new Partida(rs.getLong("id"),
                                            new Date(rs.getTimestamp("dataHora").getTime()),
                                            rs.getString("local"),
                                            null);
                    list.add(p);
                }
            }
        }
        return list;
    }
}

