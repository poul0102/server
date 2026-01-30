package dev.mps.domain.medicine.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Medicine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String itemSeq;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String itemName;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String entpName;

    @Column(columnDefinition = "json")
    private String information;
}
