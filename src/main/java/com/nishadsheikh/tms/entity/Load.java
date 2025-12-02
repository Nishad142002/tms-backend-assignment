package com.nishadsheikh.tms.entity;

import com.nishadsheikh.tms.enums.LoadStatus;
import com.nishadsheikh.tms.enums.WeightUnit;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loads")
@Data
public class Load {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID loadId;

    @Column(nullable = false)
    private String shipperId;

    @Column(nullable = false)
    private String loadingCity;

    @Column(nullable = false)
    private String unloadingCity;

    private LocalDateTime loadingDate;
    private String productType;
    private Double weight;

    @Enumerated(EnumType.STRING)
    private WeightUnit weightUnit;

    @Column(nullable = false)
    private String truckType;

    @Column(nullable = false)
    private Integer noOfTrucks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoadStatus status;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime datePosted;

    @Version
    private Long version;
}
