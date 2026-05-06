package piano.homework.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FieldDefinitionTest {

    @Test
    void shouldHoldDataCorrectly() {
        // given & when
        FieldDefinition def = new FieldDefinition("tenant_1", "score", FieldType.INTEGER);

        // then
        assertThat(def.tenantId()).isEqualTo("tenant_1");
        assertThat(def.name()).isEqualTo("score");
        assertThat(def.type()).isEqualTo(FieldType.INTEGER);
    }
}
