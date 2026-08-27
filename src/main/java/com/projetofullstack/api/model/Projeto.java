package com.projetofullstack.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.projetofullstack.api.dto.ProjetoDTO;
import com.projetofullstack.api.dto.ResponsavelResumoDTO;
import com.projetofullstack.api.model.enums.StatusProjeto;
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
 * Entidade Projeto, conforme diagrama de classes.
 * Relacionamento: * Projeto -> 1 Usuario (responsavel); 1 Projeto -> * Tarefa.
 */
@Entity
@Table(name = "projetos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 500)
    private String descricao;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_conclusao")
    private LocalDate dataConclusao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatusProjeto status = StatusProjeto.ATIVO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavel_id", nullable = false)
    private Usuario responsavel;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @OneToMany(mappedBy = "projeto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    @JsonIgnore
    private List<Tarefa> tarefas = new ArrayList<>();

    /**
     * Converte a entidade para um DTO (ProjetoDTO).
     */
    public ProjetoDTO toDTO() {
        ResponsavelResumoDTO responsavelDTO = this.responsavel != null
                ? new ResponsavelResumoDTO(this.responsavel.getId(), this.responsavel.getNome())
                : null;

        return new ProjetoDTO(
                this.id,
                this.nome,
                this.descricao,
                this.dataInicio,
                this.dataConclusao,
                this.status != null ? this.status.name() : null,
                responsavelDTO
        );
    }
}
