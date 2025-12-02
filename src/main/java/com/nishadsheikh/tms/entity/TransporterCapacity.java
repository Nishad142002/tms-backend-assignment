package com.nishadsheikh.tms.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import io.swagger.v3.oas.annotations.Hidden;

import java.util.UUID;

@Entity
@Table(name = "transporter_capacities", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"transporter_id", "truckType"})
})
@Data
public class TransporterCapacity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "transporter_id", nullable = false)
    @JsonIgnore
    @ToString.Exclude
    @Hidden
    private Transporter transporter;

    @Column(nullable = false)
    private String truckType;

    @Column(nullable = false)
    private Integer totalCount;
}
