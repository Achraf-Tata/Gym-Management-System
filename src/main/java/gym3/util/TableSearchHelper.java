package gym3.util;

import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.function.BiPredicate;

public final class TableSearchHelper {
    private TableSearchHelper() {
    }

    public static <T> void bindSearch(TextField searchField, ObservableList<T> sourceList,
                                      TableView<T> table, BiPredicate<T, String> matcher) {
        if (searchField == null || sourceList == null || table == null || matcher == null) {
            return;
        }

        String query = searchField.getText();
        FilteredList<T> filter = new FilteredList<>(sourceList, item -> matcher.test(item, query));
        searchField.textProperty().addListener((observable, oldValue, newValue) ->
                filter.setPredicate(item -> matcher.test(item, newValue)));

        SortedList<T> sortedList = new SortedList<>(filter);
        sortedList.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sortedList);
    }
}
