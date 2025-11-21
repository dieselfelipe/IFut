package model;

import java.util.Date;
import java.util.List;

public class Partida extends Entidade {
    private Date dataHora;
    private String local;
    private List<Usuario> jogadores;
    private Usuario criador;
    private boolean status;


    public Partida(Long id, Date dataHora, String local, Usuario criador) {
        super(id);
        this.dataHora = dataHora;
        this.local = local;
        this.criador = criador;
        this.status = true;
    }
    

    public Partida(Date dataHora, String local, Usuario criador) {
        this(null, dataHora, local, criador);
    }
    

    @Override
    public boolean validar() {
        if (dataHora == null) {
            return false;
        }
        if (local == null || local.trim().isEmpty()) {
            return false;
        }
        if (criador == null || !criador.validar()) {
            return false;
        }
        return dataHora.after(new Date());
    }

    public boolean podeAdicionarJogador(Usuario jogador) {
        return status && validar() && jogador != null && jogador.validar();
    }

    public Date getDataHora() {
        return dataHora;
    }

    public void setDataHora(Date dataHora) {
        this.dataHora = dataHora;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public List<Usuario> getJogadores() {
        return jogadores;
    }

    public void setJogadores(List<Usuario> jogadores) {
        this.jogadores = jogadores;
    }

    public Usuario getCriador() {
        return criador;
    }

    public void setCriador(Usuario criador) {
        this.criador = criador;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return String.format("Partida[id=%d, local=%s, data=%s]", id, local, dataHora);
    }
}