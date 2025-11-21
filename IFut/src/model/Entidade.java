
package model;

public abstract class Entidade {
    protected Long id;
    

    public Entidade(Long id) {
        this.id = id;
    }
    
    // Getters e Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
 
    public abstract boolean validar();
    

    public boolean isNovo() {
        return id == null || id == 0;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Entidade entidade = (Entidade) obj;
        return id != null && id.equals(entidade.id);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}