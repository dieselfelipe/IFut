package persistencia;

import model.Quadra;
import model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuadraDAO {

    public void salvar(Quadra quadra) throws SQLException {
        String sql = "INSERT INTO Quadra (nome, endereco, precoHora, criador_id) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, quadra.getNome());
            stmt.setString(2, quadra.getEndereco());
            stmt.setDouble(3, quadra.getPrecoHora());
            
        
            if (quadra.getCriador() != null) {
                stmt.setLong(4, quadra.getCriador().getId());
            } else {
                stmt.setNull(4, Types.BIGINT);
            }
            
            stmt.executeUpdate();
            
       
            try (ResultSet gk = stmt.getGeneratedKeys()) {
                if (gk.next()) {
                    quadra.setId(gk.getLong(1));
                }
            }
        }
    }

    public Quadra buscarPorId(Long id) throws SQLException {
        String sql = "SELECT q.*, u.id as usuario_id, u.nome as usuario_nome, u.email as usuario_email " +
                    "FROM Quadra q " +
                    "LEFT JOIN Usuario u ON q.criador_id = u.id " +
                    "WHERE q.id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarQuadraComCriador(rs);
                } else {
                    return null;
                }
            }
        }
    }

    public List<Quadra> listar() throws SQLException {
        List<Quadra> quadras = new ArrayList<>();
        String sql = "SELECT q.*, u.id as usuario_id, u.nome as usuario_nome, u.email as usuario_email " +
                    "FROM Quadra q " +
                    "LEFT JOIN Usuario u ON q.criador_id = u.id " +
                    "ORDER BY q.nome";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                quadras.add(criarQuadraComCriador(rs));
            }
        }
        return quadras;
    }

    public List<Quadra> listarPorCriador(Long criadorId) throws SQLException {
        List<Quadra> quadras = new ArrayList<>();
        String sql = "SELECT q.*, u.id as usuario_id, u.nome as usuario_nome, u.email as usuario_email " +
                    "FROM Quadra q " +
                    "LEFT JOIN Usuario u ON q.criador_id = u.id " +
                    "WHERE q.criador_id = ? " +
                    "ORDER BY q.nome";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, criadorId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    quadras.add(criarQuadraComCriador(rs));
                }
            }
        }
        return quadras;
    }

    public void atualizar(Quadra quadra) throws SQLException {
        String sql = "UPDATE Quadra SET nome = ?, endereco = ?, precoHora = ?, criador_id = ? WHERE id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, quadra.getNome());
            stmt.setString(2, quadra.getEndereco());
            stmt.setDouble(3, quadra.getPrecoHora());
            
         
            if (quadra.getCriador() != null) {
                stmt.setLong(4, quadra.getCriador().getId());
            } else {
                stmt.setNull(4, Types.BIGINT);
            }
            
            stmt.setLong(5, quadra.getId());
            stmt.executeUpdate();
        }
    }

    public void deletar(Long id) throws SQLException {
   
        if (existemAvaliacoesVinculadas(id)) {
            throw new SQLException("Não é possível deletar a quadra pois existem avaliações vinculadas a ela.");
        }
        
   
        deletarPartidasRelacionadas(id);
        
        String sql = "DELETE FROM Quadra WHERE id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    public boolean existeQuadraComNome(String nome) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM Quadra WHERE nome = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nome);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }
        }
        return false;
    }

    public List<Quadra> buscarPorNome(String nome) throws SQLException {
        List<Quadra> quadras = new ArrayList<>();
        String sql = "SELECT q.*, u.id as usuario_id, u.nome as usuario_nome, u.email as usuario_email " +
                    "FROM Quadra q " +
                    "LEFT JOIN Usuario u ON q.criador_id = u.id " +
                    "WHERE q.nome LIKE ? " +
                    "ORDER BY q.nome";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + nome + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    quadras.add(criarQuadraComCriador(rs));
                }
            }
        }
        return quadras;
    }

    public double calcularPrecoMedio() throws SQLException {
        String sql = "SELECT AVG(precoHora) as media FROM Quadra WHERE precoHora > 0";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getDouble("media");
            }
        }
        return 0.0;
    }

    public int contarQuadrasPorCriador(Long criadorId) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM Quadra WHERE criador_id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, criadorId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }

    private Quadra criarQuadraComCriador(ResultSet rs) throws SQLException {
        Quadra quadra = new Quadra(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getString("endereco"),
            rs.getDouble("precoHora"),
            null 
        );
        
 
        Long criadorId = rs.getObject("criador_id") != null ? rs.getLong("criador_id") : null;
        if (criadorId != null) {
            Usuario criador = new Usuario(
                rs.getLong("usuario_id"),
                rs.getString("usuario_nome"),
                rs.getString("usuario_email"),
                "" 
            );
            quadra.setCriador(criador);
        }
        
        return quadra;
    }

    private boolean existemAvaliacoesVinculadas(Long quadraId) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM Avaliacao WHERE quadra_id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, quadraId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }
        }
        return false;
    }


    private void deletarPartidasRelacionadas(Long quadraId) throws SQLException {
        try {
            String sql = "SELECT COUNT(*) as total FROM Partida WHERE quadra_id = ?";
            try (Connection conn = ConnectionFactory.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setLong(1, quadraId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next() && rs.getInt("total") > 0) {
                        String deleteSql = "DELETE FROM Partida WHERE quadra_id = ?";
                        try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                            deleteStmt.setLong(1, quadraId);
                            deleteStmt.executeUpdate();
                        }
                    }
                }
            }
        } catch (SQLException e) {
            // Se a coluna não existir, ignora o erro
            System.out.println("Aviso: Coluna quadra_id não encontrada na tabela Partida");
        }
    }

    // MÉTODO PARA VERIFICAR SE USUÁRIO É O CRIADOR DA QUADRA
    public boolean isCriadorDaQuadra(Long quadraId, Long usuarioId) throws SQLException {
        String sql = "SELECT criador_id FROM Quadra WHERE id = ?";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, quadraId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Long criadorId = rs.getObject("criador_id") != null ? rs.getLong("criador_id") : null;
                    return criadorId != null && criadorId.equals(usuarioId);
                }
            }
        }
        return false;
    }

    // MÉTODO PARA OBTER QUADRAS POR FAIXA DE PREÇO
    public List<Quadra> buscarPorFaixaPreco(double precoMin, double precoMax) throws SQLException {
        List<Quadra> quadras = new ArrayList<>();
        String sql = "SELECT q.*, u.id as usuario_id, u.nome as usuario_nome, u.email as usuario_email " +
                    "FROM Quadra q " +
                    "LEFT JOIN Usuario u ON q.criador_id = u.id " +
                    "WHERE q.precoHora BETWEEN ? AND ? " +
                    "ORDER BY q.precoHora";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, precoMin);
            stmt.setDouble(2, precoMax);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    quadras.add(criarQuadraComCriador(rs));
                }
            }
        }
        return quadras;
    }

    // MÉTODO PARA OBTER ESTATÍSTICAS DAS QUADRAS
    public String obterEstatisticas() throws SQLException {
        StringBuilder estatisticas = new StringBuilder();
        
        String sqlTotal = "SELECT COUNT(*) as total FROM Quadra";
        String sqlPrecoMedio = "SELECT AVG(precoHora) as media FROM Quadra WHERE precoHora > 0";
        String sqlPrecoMax = "SELECT MAX(precoHora) as maximo FROM Quadra";
        String sqlPrecoMin = "SELECT MIN(precoHora) as minimo FROM Quadra WHERE precoHora > 0";
        
        try (Connection conn = ConnectionFactory.getConnection()) {
            
            // Total de quadras
            try (PreparedStatement stmt = conn.prepareStatement(sqlTotal);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    estatisticas.append("Total de quadras: ").append(rs.getInt("total")).append("\n");
                }
            }
            
            // Preço médio
            try (PreparedStatement stmt = conn.prepareStatement(sqlPrecoMedio);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    estatisticas.append(String.format("Preço médio: R$ %.2f/hora\n", rs.getDouble("media")));
                }
            }
            
            // Preço máximo
            try (PreparedStatement stmt = conn.prepareStatement(sqlPrecoMax);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    estatisticas.append(String.format("Preço máximo: R$ %.2f/hora\n", rs.getDouble("maximo")));
                }
            }
            
            // Preço mínimo
            try (PreparedStatement stmt = conn.prepareStatement(sqlPrecoMin);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    estatisticas.append(String.format("Preço mínimo: R$ %.2f/hora\n", rs.getDouble("minimo")));
                }
            }
        }
        
        return estatisticas.toString();
    }
}
