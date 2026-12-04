package gym3.util;

import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.function.BiPredicate;
import java.util.function.Predicate;

public final class TableSearchHelper {
    private TableSearchHelper() {
    }

    public static <T> void bindSearch(TextField searchField, ObservableList<T> sourceList,
                                      TableView<T> table, BiPredicate<T, String> matcher) {
        if (searchField == null || sourceList == null || table == null || matcher == null) {
            return;
        }

        FilteredList<T> filter = new FilteredList<>(sourceList, createPredicate(searchField.getText(), matcher));
        searchField.textProperty().addListener((observable, oldValue, newValue) ->
                filter.setPredicate(createPredicate(newValue, matcher)));

        SortedList<T> sortedList = new SortedList<>(filter);
        sortedList.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sortedList);
    }

    static <T> Predicate<T> createPredicate(String query, BiPredicate<T, String> matcher) {
        if (matcher == null) {
            return item -> true;
        }
        return item -> matcher.test(item, query);
    }
}
