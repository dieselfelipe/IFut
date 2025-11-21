package persistencia;

import model.Avaliacao;
import model.Usuario;
import model.Quadra;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AvaliacaoDAO {

    public void salvar(Avaliacao avaliacao) throws SQLException {
        String sql = "INSERT INTO Avaliacao (avaliador_id, quadra_id, nota, comentario, data) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, avaliacao.getAvaliador().getId());
            stmt.setLong(2, avaliacao.getQuadra().getId());
            stmt.setInt(3, avaliacao.getNota());
            
            if (avaliacao.getComentario() != null) {
                stmt.setString(4, avaliacao.getComentario());
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }
            
            stmt.setTimestamp(5, new Timestamp(avaliacao.getData().getTime()));
            stmt.executeUpdate();
            
            try (ResultSet gk = stmt.getGeneratedKeys()) {
                if (gk.next()) {
                    avaliacao.setId(gk.getLong(1));
                }
            }
        }
    }

    public Avaliacao buscarPorId(Long id) throws SQLException {
        String sql = "SELECT a.*, u.nome as usuario_nome, u.email, q.nome as quadra_nome " +
                    "FROM Avaliacao a " +
                    "JOIN Usuario u ON a.avaliador_id = u.id " +
                    "JOIN Quadra q ON a.quadra_id = q.id " +
                    "WHERE a.id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    
                    Usuario avaliador = new Usuario(
                        rs.getLong("avaliador_id"),
                        rs.getString("usuario_nome"),
                        rs.getString("email"),
                        "" 
                    );
                    
                    Quadra quadra = new Quadra(
                        rs.getLong("quadra_id"),
                        rs.getString("quadra_nome"),
                        "", 
                        0.0, 
                        null 
                    );
                    
                    Avaliacao avaliacao = new Avaliacao(
                        rs.getLong("id"),
                        avaliador,
                        quadra,
                        rs.getInt("nota"),
                        rs.getString("comentario")
                    );
                    
                    avaliacao.setData(new java.util.Date(rs.getTimestamp("data").getTime()));
                    return avaliacao;
                } else {
                    return null;
                }
            }
        }
    }

    public List<Avaliacao> listarTodas() throws SQLException {
        List<Avaliacao> avaliacoes = new ArrayList<>();
        String sql = "SELECT a.*, u.nome as usuario_nome, u.email, q.nome as quadra_nome " +
                    "FROM Avaliacao a " +
                    "JOIN Usuario u ON a.avaliador_id = u.id " +
                    "JOIN Quadra q ON a.quadra_id = q.id " +
                    "ORDER BY a.data DESC"; 
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Usuario avaliador = new Usuario(
                    rs.getLong("avaliador_id"),
                    rs.getString("usuario_nome"),
                    rs.getString("email"),
                    ""
                );
                
                Quadra quadra = new Quadra(
                    rs.getLong("quadra_id"),
                    rs.getString("quadra_nome"),
                    "",
                    0.0,
                    null
                );
                
                Avaliacao avaliacao = new Avaliacao(
                    rs.getLong("id"),
                    avaliador,
                    quadra,
                    rs.getInt("nota"),
                    rs.getString("comentario")
                );
                
                avaliacao.setData(new java.util.Date(rs.getTimestamp("data").getTime())); 
                avaliacoes.add(avaliacao);
            }
        }
        return avaliacoes;
    }

    public List<Avaliacao> listarPorQuadra(Long quadraId) throws SQLException {
        List<Avaliacao> avaliacoes = new ArrayList<>();
        String sql = "SELECT a.*, u.nome as usuario_nome, u.email, q.nome as quadra_nome " +
                    "FROM Avaliacao a " +
                    "JOIN Usuario u ON a.avaliador_id = u.id " +
                    "JOIN Quadra q ON a.quadra_id = q.id " +
                    "WHERE a.quadra_id = ? " +
                    "ORDER BY a.data DESC"; 
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, quadraId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Usuario avaliador = new Usuario(
                        rs.getLong("avaliador_id"),
                        rs.getString("usuario_nome"),
                        rs.getString("email"),
                        ""
                    );
                    
                    Quadra quadra = new Quadra(
                        rs.getLong("quadra_id"),
                        rs.getString("quadra_nome"),
                        "",
                        0.0,
                        null
                    );
                    
                    Avaliacao avaliacao = new Avaliacao(
                        rs.getLong("id"),
                        avaliador,
                        quadra,
                        rs.getInt("nota"),
                        rs.getString("comentario")
                    );
                    
                    avaliacao.setData(new java.util.Date(rs.getTimestamp("data").getTime())); 
                    avaliacoes.add(avaliacao);
                }
            }
        }
        return avaliacoes;
    }

    public void atualizar(Avaliacao avaliacao) throws SQLException {
        String sql = "UPDATE Avaliacao SET nota = ?, comentario = ? WHERE id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, avaliacao.getNota());
            
            if (avaliacao.getComentario() != null) {
                stmt.setString(2, avaliacao.getComentario());
            } else {
                stmt.setNull(2, Types.VARCHAR);
            }
            
            stmt.setLong(3, avaliacao.getId());
            stmt.executeUpdate();
        }
    }

    public void deletar(Long id) throws SQLException {
        String sql = "DELETE FROM Avaliacao WHERE id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    public double calcularMediaQuadra(Long quadraId) throws SQLException {
        String sql = "SELECT AVG(nota) as media FROM Avaliacao WHERE quadra_id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, quadraId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("media");
                }
            }
        }
        return 0.0;
    }

    public int contarAvaliacoesPorQuadra(Long quadraId) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM Avaliacao WHERE quadra_id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, quadraId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }
}