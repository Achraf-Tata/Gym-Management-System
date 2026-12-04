package gym3.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class TableSearchHelperTest {

    @Test
    void ignoresNullInputsWithoutThrowing() {
        ObservableList<String> items = FXCollections.observableArrayList("Alex", "Mina");

        assertThatCode(() -> TableSearchHelper.bindSearch(null, items, null, (s, q) -> true))
                .doesNotThrowAnyException();
        assertThatCode(() -> TableSearchHelper.bindSearch(null, null, null, null))
                .doesNotThrowAnyException();
    }

    @Test
    void filtersObservableListItemsWithMatcherPredicate() {
        ObservableList<String> items = FXCollections.observableArrayList("Alex Rivera", "Mina Patel", "Sam Lee");
        FilteredList<String> filtered = new FilteredList<>(items);

        filtered.setPredicate(TableSearchHelper.createPredicate(
                "mina",
                (name, query) -> query == null || query.isBlank() || name.toLowerCase().contains(query.toLowerCase())
        ));
        assertThat(filtered).containsExactly("Mina Patel");

        filtered.setPredicate(TableSearchHelper.createPredicate(
                "",
                (name, query) -> query == null || query.isBlank() || name.toLowerCase().contains(query.toLowerCase())
        ));
        assertThat(filtered).containsExactly("Alex Rivera", "Mina Patel", "Sam Lee");

        filtered.setPredicate(TableSearchHelper.createPredicate("any", null));
        assertThat(filtered).hasSize(3);
    }
}
