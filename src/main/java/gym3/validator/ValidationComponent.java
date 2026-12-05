package gym3.validator;

import java.util.List;

/** A single check or a group of checks that can report zero or more errors. */
@FunctionalInterface
public interface ValidationComponent<T> {
    List<String> errors(T target);
}
