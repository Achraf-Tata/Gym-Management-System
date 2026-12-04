package gym3.util;

import gym3.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SceneNavigatorTest {

    private final SceneNavigator navigator = new SceneNavigator();

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void rejectsNullOrBlankFxmlPaths(String fxmlPath) {
        assertThatThrownBy(() -> navigator.navigateTo(null, fxmlPath))
                .isInstanceOf(ValidationException.class)
                .hasMessage("FXML path cannot be null or blank");
    }

    @Test
    void failsFastWhenFxmlResourceDoesNotExist() {
        assertThatThrownBy(() -> navigator.navigateTo(null, "/gym3/view/DoesNotExist.fxml", "Missing"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("/gym3/view/DoesNotExist.fxml");
    }
}
