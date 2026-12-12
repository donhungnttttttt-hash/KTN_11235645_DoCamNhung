package db.demo;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

class ProjectProductCodesTest {
    @Test void mapsAllTwelveUniqueProjectsAndBothPhotoAliases() {
        assertThat(V58__project_product_codes.RENAMES).hasSize(12);
        assertThat(V58__project_product_codes.RENAMES.stream().map(V58__project_product_codes.Rename::code)).doesNotHaveDuplicates().contains("S+","SPP","S+ Classic");
        assertThat(V58__project_product_codes.cleanText("TMS-DEMO47-02-1 / FIELD-PHOTO-185 / TMS-DEMO47-01-2","S+")).isEqualTo("S+-1 / S+-185 / S+ Drawing-2");
    }
    @Test void replacesBadgesAndLabelsWithoutChangingLoginIdentifiersOrEmails() {
        assertThat(V58__project_product_codes.cleanText("[DEMO47] Ticket DEMO47: QA DEMO47, DEMO47 1.0.0; syp.demo47.pm2; demo@example.com","S+ Docs"))
            .isEqualTo("Ticket S+ Docs: QA S+ Docs, S+ Docs 1.0.0; syp.demo47.pm2; demo@example.com");
        assertThat(V58__project_product_codes.cleanText(null,"S+")).isNull();
        assertThat(V58__project_product_codes.cleanDisplayName("[Demo22] Tester 01")).isEqualTo("Tester 01");
        assertThat(V58__project_product_codes.cleanDisplayName("DEMO34 · DEV · dev01")).isEqualTo("DEV · dev01");
    }
    @Test void rejectsAnOccupiedCodeBeforeWritingAnything() {
        var db=mock(JdbcTemplate.class);
        when(db.queryForList("SELECT * FROM projects WHERE code=? FOR UPDATE","SYP-DEMO-20")).thenReturn(List.of(Map.of("id",1L)));
        when(db.queryForList("SELECT id FROM projects WHERE code=? AND id<>?","S+ Classic",1L)).thenReturn(List.of(Map.of("id",999L)));
        assertThatThrownBy(()->new V58__project_product_codes().rename(db)).isInstanceOf(IllegalStateException.class);
        assertThat(mockingDetails(db).getInvocations()).noneSatisfy(i->assertThat(i.getMethod().getName()).isEqualTo("update"));
    }
    @Test void skipsUnrelatedDatabases() {
        var db=mock(JdbcTemplate.class);new V58__project_product_codes().rename(db);
        assertThat(mockingDetails(db).getInvocations()).allSatisfy(i->assertThat(i.getMethod().getName()).isEqualTo("queryForList"));
    }
}
