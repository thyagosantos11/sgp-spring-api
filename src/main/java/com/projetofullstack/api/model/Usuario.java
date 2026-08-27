package com.projetofullstack.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.projetofullstack.api.dto.UsuarioDTO;
import com.projetofullstack.api.model.enums.StatusUsuario;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade Usuario, conforme diagrama de classes.
 */
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** Hash bcrypt da senha. Nunca exposto via toDTO(). */
    @JsonIgnore
    @Column(nullable = false, length = 255)
    private String senha;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatusUsuario status = StatusUsuario.ATIVO;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @OneToMany(mappedBy = "responsavel", fetch = FetchType.LAZY)
    @Builder.Default
    @JsonIgnore
    private List<Projeto> projetos = new ArrayList<>();

    /**
     * Converte a entidade para um DTO seguro (nunca expõe a senha).
     */
    public UsuarioDTO toDTO() {
        return new UsuarioDTO(
                this.id,
                this.nome,
                this.cpf,
                this.email,
                this.dataNascimento,
                this.status != null ? this.status.name() : null
        );
    }
}
