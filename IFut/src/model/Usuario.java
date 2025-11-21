package model;

import java.util.List;

public class Usuario extends Entidade {
    private String nome;
    private String email;
    private String senha;
    private List<Partida> partidasCriadas;
    private List<Partida> partidasEntradas;
    private List<Avaliacao> avaliacoes;


    public Usuario(Long id, String nome, String email, String senha) {
        super(id); 
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    public Usuario(String nome, String email, String senha) {
        this(null, nome, email, senha);
    }

    @Override
    public boolean validar() {
        if (nome == null || nome.trim().isEmpty()) {
            return false;
        }
        if (email == null || !email.contains("@") || email.trim().isEmpty()) {
            return false;
        }
        if (senha == null || senha.length() < 6) {
            return false;
        }
        return true;
    }
 
    public boolean podeCriarPartida() {
        return validar(); 
    }
    
   
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public List<Partida> getPartidasCriadas() {
        return partidasCriadas;
    }

    public void setPartidasCriadas(List<Partida> partidasCriadas) {
        this.partidasCriadas = partidasCriadas;
    }

    public List<Partida> getPartidasEntradas() {
        return partidasEntradas;
    }

    public void setPartidasEntradas(List<Partida> partidasEntradas) {
        this.partidasEntradas = partidasEntradas;
    }

    public List<Avaliacao> getAvaliacoes() {
        return avaliacoes;
    }

    public void setAvaliacoes(List<Avaliacao> avaliacoes) {
        this.avaliacoes = avaliacoes;
    }
    
    @Override
    public String toString() {
        return String.format("Usuario[id=%d, nome=%s, email=%s]", id, nome, email);
    }
}