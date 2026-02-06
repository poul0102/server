package dev.mps.domain.medicine.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Medicine {

    public static final String ID_FIELD = "id";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String itemSeq;

    @Column(nullable = false, length = 700)
    private String itemName;

    @Column(nullable = false)
    private String entpName;

    @Column(columnDefinition = "json")
    private String information;
}
