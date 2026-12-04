package gym3.util;

import javafx.scene.control.ButtonType;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class DialogHelperTest {

    @Test
    void usesFallbackTitleWhenCustomTitleIsNullOrBlank() {
        assertThat(DialogHelper.resolveTitle(null, "Error Message")).isEqualTo("Error Message");
        assertThat(DialogHelper.resolveTitle("   ", "Information Message")).isEqualTo("Information Message");
        assertThat(DialogHelper.resolveTitle("Custom Title", "Confirmation Message")).isEqualTo("Custom Title");
    }

    @Test
    void onlyAcceptsExplicitOkButtonAsConfirmed() {
        assertThat(DialogHelper.isConfirmed(Optional.of(ButtonType.OK))).isTrue();
        assertThat(DialogHelper.isConfirmed(Optional.of(ButtonType.CANCEL))).isFalse();
        assertThat(DialogHelper.isConfirmed(Optional.of(ButtonType.CLOSE))).isFalse();
        assertThat(DialogHelper.isConfirmed(Optional.empty())).isFalse();
        assertThat(DialogHelper.isConfirmed(null)).isFalse();
    }
}
