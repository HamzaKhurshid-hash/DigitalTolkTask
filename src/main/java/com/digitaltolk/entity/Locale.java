package com.digitaltolk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "locales", indexes = {
    @Index(name = "idx_locale_code", columnList = "code", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Locale {

    @Id
    @Column(name = "code", length = 10)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @OneToMany(mappedBy = "locale", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Translation> translations = new HashSet<>();
}

