package gym3.exception;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionHierarchyTest {

    @Test
    void domainExceptionsExtendRuntimeException() {
        assertThat(new DatabaseException("db failure")).isInstanceOf(RuntimeException.class);
        assertThat(new ValidationException("invalid input")).isInstanceOf(RuntimeException.class);
        assertThat(new AuthenticationException("bad credentials")).isInstanceOf(RuntimeException.class);
        assertThat(new EntityNotFoundException("missing entity")).isInstanceOf(RuntimeException.class);
        assertThat(new ReportException("report failed")).isInstanceOf(RuntimeException.class);
    }

    @Test
    void preservesMessageAndRootCause() {
        SQLException sqlCause = new SQLException("Connection timed out");
        DatabaseException dbException = new DatabaseException("Could not query member table", sqlCause);
        assertThat(dbException.getMessage()).isEqualTo("Could not query member table");
        assertThat(dbException.getCause()).isSameAs(sqlCause);

        IllegalArgumentException argCause = new IllegalArgumentException("Negative amount");
        ValidationException validationException = new ValidationException("Invalid payment", argCause);
        assertThat(validationException.getMessage()).isEqualTo("Invalid payment");
        assertThat(validationException.getCause()).isSameAs(argCause);

        SecurityException authCause = new SecurityException("Locked");
        AuthenticationException authException = new AuthenticationException("Sign in denied", authCause);
        assertThat(authException.getMessage()).isEqualTo("Sign in denied");
        assertThat(authException.getCause()).isSameAs(authCause);

        IllegalStateException notFoundCause = new IllegalStateException("Absent");
        EntityNotFoundException notFoundException = new EntityNotFoundException("Plan missing", notFoundCause);
        assertThat(notFoundException.getMessage()).isEqualTo("Plan missing");
        assertThat(notFoundException.getCause()).isSameAs(notFoundCause);

        RuntimeException reportCause = new RuntimeException("Jasper failure");
        ReportException reportException = new ReportException("Export failed", reportCause);
        assertThat(reportException.getMessage()).isEqualTo("Export failed");
        assertThat(reportException.getCause()).isSameAs(reportCause);
    }
}
