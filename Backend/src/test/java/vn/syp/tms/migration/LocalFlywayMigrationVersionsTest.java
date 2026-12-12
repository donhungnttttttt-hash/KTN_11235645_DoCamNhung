package vn.syp.tms.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

class LocalFlywayMigrationVersionsTest {
    @Test void sqlAndLocalDemoMigrationsHaveUniqueVersions() throws Exception {
        var resolver = new PathMatchingResourcePatternResolver();
        var pattern = Pattern.compile("V([0-9]+(?:[._][0-9]+)*)__.*\\.(?:sql|class)");
        var versions = new TreeMap<MigrationVersion, ArrayList<String>>();
        for (var location : new String[]{"classpath*:db/migration/V*.sql", "classpath*:db/demo/V*.class"}) {
            for (var resource : resolver.getResources(location)) {
                var name = resource.getFilename();
                if (name == null || name.contains("$")) continue;
                var match = pattern.matcher(name);
                if (match.matches()) {
                    versions.computeIfAbsent(MigrationVersion.fromVersion(match.group(1)), key -> new ArrayList<>()).add(name);
                }
            }
        }
        assertThat(versions).as("Discovered local Flyway migrations").isNotEmpty();
        var duplicates = versions.entrySet().stream().filter(entry -> entry.getValue().size() > 1)
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        assertThat(duplicates).as("SQL and demo migrations share one Flyway version namespace").isEmpty();
    }
}
