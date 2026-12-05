package gym3;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.fail;

class CiDemoTest {
    @Test
    void demonstratesAFailedCiRun() {
        fail("Intentional failure for the CI demo");
    }
}