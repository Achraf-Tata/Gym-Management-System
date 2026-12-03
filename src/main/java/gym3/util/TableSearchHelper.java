package gym3.util;

import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.function.BiPredicate;

public final class TableSearchHelper {

    private static final String FILTER_PROPERTY_KEY = "gym3.tableFilter";

    private TableSearchHelper() {
    }

    public static <T> void bindSearch(TextField searchField, ObservableList<T> sourceList,
                                      TableView<T> table, BiPredicate<T, String> matcher) {
        if (searchField == null || sourceList == null || table == null || matcher == null) {
            return;
        }

        FilteredList<T> filter = new FilteredList<>(sourceList, item -> true);
        updatePredicate(filter, searchField.getText(), matcher);

        Object previousListener = searchField.getProperties().get(FILTER_PROPERTY_KEY);
        if (previousListener == null) {
            searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                Object currentFilter = searchField.getProperties().get(FILTER_PROPERTY_KEY);
                if (currentFilter instanceof FilteredList<?>) {
                    @SuppressWarnings("unchecked")
                    FilteredList<T> typedFilter = (FilteredList<T>) currentFilter;
                    updatePredicate(typedFilter, newValue, matcher);
                }
            });
        }
        searchField.getProperties().put(FILTER_PROPERTY_KEY, filter);

        SortedList<T> sortedList = new SortedList<>(filter);
        sortedList.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sortedList);
    }

    private static <T> void updatePredicate(FilteredList<T> filter, String query,
                                            BiPredicate<T, String> matcher) {
        if (query == null || query.isEmpty()) {
            filter.setPredicate(item -> true);
            return;
        }
        String normalizedKey = query.toLowerCase();
        filter.setPredicate(item -> matcher.test(item, normalizedKey));
    }
}
