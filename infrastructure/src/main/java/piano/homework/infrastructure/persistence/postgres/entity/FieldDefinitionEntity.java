package piano.homework.infrastructure.persistence.postgres.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import piano.homework.domain.FieldType;

@Entity
@Table(name = "field_definitions", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"tenant_id", "name"})
})
@Getter
@Setter
public class FieldDefinitionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String tenantId;
    @Column(nullable = false)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FieldType type;

}
