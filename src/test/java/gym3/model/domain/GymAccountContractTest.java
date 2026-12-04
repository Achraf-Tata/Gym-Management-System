package gym3.model.domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.BiFunction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class GymAccountContractTest {
    private static final String ACCOUNT_ID = "account@example.com";
    private static final String DISPLAY_NAME = "Account Name";
    private static final List<BiFunction<String, String, GymAccount>> ACCOUNT_FACTORIES = List.of(
            (id, name) -> new Member(null, null, id, name, null, null, null,
                    null, null, null, null, null, null),
            (id, name) -> new Coach(id, name, null, null, null, null, null),
            (id, name) -> new Admin(name, id)
    );

    @Test
    void eachAccountExposesTheSameIdentityGuarantees() {
        List<GymAccount> accounts = ACCOUNT_FACTORIES.stream()
                .map(create -> create.apply(ACCOUNT_ID, DISPLAY_NAME))
                .toList();

        assertThat(accounts).allSatisfy(account -> {
            assertThat(account.accountId()).isEqualTo(ACCOUNT_ID);
            assertThat(account.name()).isEqualTo(DISPLAY_NAME);
            assertThat(account.getDisplayName()).isEqualTo(DISPLAY_NAME);
            assertThat(account.phone()).isNull();
            assertThat(account.gender()).isNull();
        });
        assertThat(accounts).extracting(GymAccount::email).containsExactly(null, null, ACCOUNT_ID);
    }

    @Test
    void allAccountTypesRequireAnIdAndNameAtConstruction() {
        for (var create : ACCOUNT_FACTORIES) {
            assertThatNullPointerException().isThrownBy(() -> create.apply(null, DISPLAY_NAME))
                    .withMessage("accountId");
            assertThatNullPointerException().isThrownBy(() -> create.apply(ACCOUNT_ID, null))
                    .withMessage("name");
        }
    }

    @Test
    void allAccountTypesHonorTheObjectEqualityContract() {
        for (var create : ACCOUNT_FACTORIES) {
            GymAccount account = create.apply(ACCOUNT_ID, DISPLAY_NAME);
            GymAccount copy = create.apply(ACCOUNT_ID, DISPLAY_NAME);

            assertThat(account.equals(null)).isFalse();
            assertThat(account).isNotEqualTo(ACCOUNT_ID);
            assertThat(account).isEqualTo(copy).hasSameHashCodeAs(copy);
            assertThat(copy).isEqualTo(account);
        }
    }
}
