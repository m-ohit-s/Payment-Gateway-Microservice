package com.myspace.payment_gateway.merchant_service.entity;

import com.myspace.payment_gateway.commonlib.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "customer",
        indexes = {
                @Index(name = "idx_customer_merchant_id", columnList = "merchant_id"),
                @Index(name = "idx_customer_email", columnList = "email"),
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_customer_merchant", columnNames = "merchant_id,email")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Customer extends BaseEntity {
    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(length = 200)
    private String name;
    @Column(length = 200)
    private String email;
    @Column(length = 20)
    private String contactNumber;

    private LocalDateTime deletedAt;
}
