package model;

import java.util.Date;

public class Avaliacao extends Entidade {
    private Usuario avaliador;
    private Quadra quadra;
    private int nota;
    private String comentario;
    private Date data;

    public Avaliacao(Long id, Usuario avaliador, Quadra quadra, int nota, String comentario) {
        super(id);
        this.avaliador = avaliador;
        this.quadra = quadra;
        this.nota = nota;
        this.comentario = comentario;
        this.data = new Date();
    }

    public Avaliacao(Usuario avaliador, Quadra quadra, int nota, String comentario) {
        this(null, avaliador, quadra, nota, comentario);
    }

    public Avaliacao(Usuario avaliador, Quadra quadra, int nota) {
        this(null, avaliador, quadra, nota, null);
    }

    @Override
    public boolean validar() {
        if (avaliador == null || !avaliador.validar()) {
            return false;
        }
        if (quadra == null || !quadra.validar()) {
            return false;
        }
        if (nota < 1 || nota > 10) {
            return false;
        }
        if (comentario != null && comentario.length() > 1000) {
            return false;
        }
        return true;
    }

    public boolean isPositiva() {
        return nota >= 7;
    }
    
    public boolean isCritica() {
        return nota <= 3;
    }
    
    public String getClassificacao() {
        if (nota >= 9) return "⭐️⭐️⭐️⭐️⭐️ Excelente";
        if (nota >= 7) return "⭐️⭐️⭐️⭐️ Boa";
        if (nota >= 5) return "⭐️⭐️⭐️ Regular";
        if (nota >= 3) return "⭐️⭐️ Ruim";
        return "⭐️ Péssima";
    }
    
    public boolean temComentario() {
        return comentario != null && !comentario.trim().isEmpty();
    }
    
    public String getComentarioResumido() {
        if (!temComentario()) {
            return "Sem comentário";
        }
        return comentario.length() > 50 ? comentario.substring(0, 50) + "..." : comentario;
    }
    
    public String exibirDetalhes() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DETALHES DA AVALIAÇÃO ===\n");
        sb.append("ID: ").append(id).append("\n");
        sb.append("Nota: ").append(nota).append("/10 - ").append(getClassificacao()).append("\n");
        sb.append("Quadra: ").append(quadra.getNome()).append("\n");
        sb.append("Avaliador: ").append(avaliador.getNome()).append(" (").append(avaliador.getEmail()).append(")\n");
        if (temComentario()) {
            sb.append("Comentário: ").append(comentario).append("\n");
        }
        sb.append("Data: ").append(new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(data)).append("\n");
        return sb.toString();
    }
    
    public Usuario getAvaliador() {
        return avaliador;
    }

    public void setAvaliador(Usuario avaliador) {
        this.avaliador = avaliador;
    }

    public Quadra getQuadra() {
        return quadra;
    }

    public void setQuadra(Quadra quadra) {
        this.quadra = quadra;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Date getData() {
        return data;
    }

    public void setData(Date data) {
        this.data = data;
    }
    
    @Override
    public String toString() {
        return String.format("Avaliação[ID: %d | Nota: %d/10 | Quadra: %s | Avaliador: %s]", 
            id, nota, quadra.getNome(), avaliador.getNome());
    }

    public static Avaliacao criarAvaliacaoRapida(Usuario avaliador, int nota, Quadra quadra) {
        return new Avaliacao(avaliador, quadra, nota);
    }

    public String getEmojiNota() {
        switch (nota) {
            case 10: return "🎉";
            case 9: return "😊";
            case 8: return "🙂";
            case 7: return "😐";
            case 6: return "😕";
            case 5: return "😟";
            case 4: return "😠";
            case 3: return "😡";
            case 2: return "💀";
            case 1: return "🤮";
            default: return "❓";
        }
    }
}