package dev.dedycker.review;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;


@SpringBootTest
class ModularityTests {

    @Test
    void verifiesModularStructure() {
        ApplicationModules modules = ApplicationModules.of(ReviewApplication.class);
        modules.verify();
}

@Test
void writesDocumentation() {
    ApplicationModules modules = ApplicationModules.of(ReviewApplication.class);
    new Documenter(modules).writeDocumentation();
}
}