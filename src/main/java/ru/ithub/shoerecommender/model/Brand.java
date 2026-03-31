package ru.ithub.shoerecommender.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "brands")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty(message = "Название бренда не может быть пустым")
    @Size(min = 1, max = 100)
    @Column(unique = true)
    private String name;

    @Size(max = 100)
    private String country;

    @Column(columnDefinition = "TEXT")
    private String description;
}
