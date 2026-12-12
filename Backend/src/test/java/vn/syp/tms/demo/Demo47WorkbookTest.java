package vn.syp.tms.demo;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import vn.syp.tms.testcase.TestCaseWorkbook;

class Demo47WorkbookTest {
    @Test void allThirteenPreparedWorkbooksImportWithoutOldExecutionData() throws Exception {
        var manifest = new ObjectMapper().readTree(resource("manifest.json"));
        assertThat(manifest.size()).isEqualTo(13);
        int total = 0;
        int adjustments = 0;
        for (var entry : manifest) {
            var original = resource(entry.path("original").asText());
            var prepared = resource(entry.path("prepared").asText());
            assertThat(hash(original)).isEqualTo(entry.path("originalSha256").asText());
            assertThat(hash(prepared)).isEqualTo(entry.path("preparedSha256").asText());
            var parsed = new TestCaseWorkbook().parseFeature(new MockMultipartFile("file", entry.path("fileName").asText(),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", prepared));
            assertThat(parsed.rows()).hasSize(entry.path("rows").asInt());
            assertThat(parsed.rows()).allSatisfy(row -> {
                assertThat(row.caseNo()).isNotBlank();
                assertThat(row.sourceColumns()).hasSize(9);
                assertThat(row.sourceReference()).isEmpty();
            });
            assertThat(parsed.rows().stream().map(row -> row.caseNo()).distinct().count()).isEqualTo(parsed.rows().size());
            total += parsed.rows().size();
            adjustments += entry.path("identityAdjustments").size();
        }
        assertThat(total).isEqualTo(1807);
        assertThat(adjustments).isEqualTo(2);
    }

    private byte[] resource(String name) throws Exception {
        try (var stream = Objects.requireNonNull(getClass().getResourceAsStream("/demo47/" + name))) {
            return stream.readAllBytes();
        }
    }

    private String hash(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
}
