package br.com.joaocastro.usuario.infra.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Endereco {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "rua")
    private  String rua;
    @Column(name = "numero")
    private Long numero;
    @Column(name = "complemento" , length = 10)
    private String complemento;
    @Column(name = "cidade", length = 150)
    private  String cidade;
    @Column(name = "estado")
    private String estado;
    @Column(name = "cep")
    private String cep;

}
