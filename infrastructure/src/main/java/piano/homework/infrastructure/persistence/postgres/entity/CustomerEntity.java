package piano.homework.infrastructure.persistence.postgres.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "customers", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"tenant_id", "public_id"})
})
@Getter
@Setter
public class CustomerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //Surrogate key
    @Column(nullable = false)
    private String tenantId; // tenant_id: tenant_123
    @Column(nullable = false)
    private String publicId; // id: cus_123
    private String firstName;
    private String lastName;
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> genericFields;
}
