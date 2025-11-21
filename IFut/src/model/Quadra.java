package model;

import java.util.List;

public class Quadra extends Entidade {
    private String nome;
    private String endereco;
    private double precoHora;
    private List<Avaliacao> avaliacoes;
    private Usuario criador;


    public Quadra(Long id, String nome, String endereco, double precoHora, Usuario criador) {
        super(id);
        this.nome = nome;
        this.endereco = endereco;
        this.precoHora = precoHora;
        this.criador = criador;
    }
    

    public Quadra(String nome, String endereco, double precoHora, Usuario criador) {
        this(null, nome, endereco, precoHora, criador);
    }

    @Override
    public boolean validar() {
        if (nome == null || nome.trim().isEmpty()) {
            return false;
        }
        if (endereco == null || endereco.trim().isEmpty()) {
            return false;
        }
        if (precoHora <= 0) {
            return false;
        }
        if (criador == null || !criador.validar()) {
            return false;
        }
        return true;
    }

    public boolean temPrecoAcessivel() {
        return precoHora <= 100.0; 
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public double getPrecoHora() {
        return precoHora;
    }

    public void setPrecoHora(double precoHora) {
        this.precoHora = precoHora;
    }

    public List<Avaliacao> getAvaliacoes() {
        return avaliacoes;
    }

    public void setAvaliacoes(List<Avaliacao> avaliacoes) {
        this.avaliacoes = avaliacoes;
    }

    public Usuario getCriador() {
        return criador;
    }

    public void setCriador(Usuario criador) {
        this.criador = criador;
    }
    
    @Override
    public String toString() {
        return String.format("Quadra[id=%d, nome=%s, preco=%.2f]", id, nome, precoHora);
    }
}