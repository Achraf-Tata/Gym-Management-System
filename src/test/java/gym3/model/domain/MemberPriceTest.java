package gym3.model.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class MemberPriceTest {
    @ParameterizedTest
    @CsvSource({"12.50, 12.5", "0, 0.0", ",", "'',", "invalid,", "NaN,", "Infinity,"})
    void readsOnlyFiniteStoredPrices(String price, Double expected) {
        Member member = Member.builder().memberId("M-1").name("Taylor").price(price).build();
        assertThat(member.priceAmount()).isEqualTo(expected);
    }
}
