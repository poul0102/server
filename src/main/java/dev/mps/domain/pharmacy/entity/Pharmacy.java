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

    @Column(nullable = false, unique = true)
    private String ykiho;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 300)
    private String address;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(precision = 9, scale = 6)
    private BigDecimal x;

    @Column(precision = 9, scale = 7)
    private BigDecimal y;
}
