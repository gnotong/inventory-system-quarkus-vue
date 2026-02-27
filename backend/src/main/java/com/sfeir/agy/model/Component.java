package com.sfeir.agy.model;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "component")
public class Component extends PanacheEntityBase {
    
    @Id
    @UuidGenerator
    public UUID id;

    @NotNull
    public String name;

    @NotNull
    @Column(unique = true)
    public String reference;

    @Min(value = 0, message = "quantity must not be negative")
    public int quantity;

    @ManyToOne
    @JoinColumn(name = "category_id")
    public Category category;
}
