package db.demo;

import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ProjectLabelPunctuationTest {
    @Test void cleansSentencePunctuationButPreservesUsernamesEmailsAndDomains() {
        assertThat(V59__project_label_punctuation.cleanLabel("demo. DEMO47. (DEMO); syp.demo47.pm2 demo@example.com demo.example.com","S+"))
            .isEqualTo("S+. S+. (S+); syp.demo47.pm2 demo@example.com demo.example.com");
    }
}
