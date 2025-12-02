package com.nishadsheikh.tms.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;
import java.util.UUID;


@Entity
@Table(name = "transporters")
@Data
public class Transporter {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID transporterId;

    @Column(nullable = false)
    private String companyName;

    private Double rating;

    @OneToMany(mappedBy = "transporter", cascade = CascadeType.ALL)
    private List<TransporterCapacity> capacities;
}
