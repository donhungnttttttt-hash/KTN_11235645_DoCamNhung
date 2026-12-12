package vn.syp.tms.project;

import static org.assertj.core.api.Assertions.*;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class ProjectCodeValidationTest {
    @Test void acceptsProductCodesAndRejectsUnsafeOrAmbiguousSpacing() {
        try(var factory=Validation.buildDefaultValidatorFactory()) {
            var validator=factory.getValidator();
            for(String code:new String[]{"S+","SPP","S+ Classic","SPP Web","PRJ-01","SPP_iOS"})
                assertThat(validator.validate(new ProjectDtos.CreateProject(code,"Project","","UTC"))).as(code).isEmpty();
            for(String code:new String[]{"S"," S+","S+ ","S+  Classic","S+/Web","<script>","SPP\nWeb","A".repeat(33)})
                assertThat(validator.validate(new ProjectDtos.CreateProject(code,"Project","","UTC"))).as(code).isNotEmpty();
        }
    }
}
