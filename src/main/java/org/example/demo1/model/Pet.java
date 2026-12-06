package org.example.demo1.model;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "pets")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nome;

    @Column(nullable = false, length = 40)
    private String especie;

    @Column(nullable = false, length = 60)
    private String raca;

    @Column(nullable = false)
    private Double pesoKg;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente tutor;

    public Pet() {
    }

    public Pet(String nome, String especie, String raca, Double pesoKg, Cliente tutor) {
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.pesoKg = pesoKg;
        this.tutor = tutor;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaca() {
        return raca;
    }

    public void setRaca(String raca) {
        this.raca = raca;
    }

    public Double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(Double pesoKg) {
        this.pesoKg = pesoKg;
    }

    public Cliente getTutor() {
        return tutor;
    }

    public void setTutor(Cliente tutor) {
        this.tutor = tutor;
    }

    public String getNomeTutor() {
        return tutor != null ? tutor.getNome() : "";
    }

    @Override
    public String toString() {
        String tutorNome = tutor != null ? tutor.getNome() : "Sem tutor";
        return nome + " - " + especie + " (" + tutorNome + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pet pet)) return false;
        return id != null && Objects.equals(id, pet.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}