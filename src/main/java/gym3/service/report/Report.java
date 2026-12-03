package gym3.service.report;

public interface Report {

    void generate(String parameter);

    default void generate() {
        generate(null);
    }
}
