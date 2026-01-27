package dev.mps.domain.pharmacy.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pharmacy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String address;

    private String phoneNumber;

    @Column(precision = 9, scale = 6)
    private BigDecimal x;

    @Column(precision = 9, scale = 7)
    private BigDecimal y;
}
