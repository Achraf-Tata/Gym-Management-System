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
            (id, name) -> Member.builder().memberId(id).name(name).build(),
            (id, name) -> Coach.builder().coachId(id).name(name).build(),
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

    @Test
    void segregatesDomainRolesByAccountType() {
        Member member = Member.builder()
                .memberId("M-10")
                .name("Nora")
                .email("nora@gym.com")
                .phone("0611223344")
                .price("450")
                .status("Paid")
                .build();
        Coach coach = Coach.builder()
                .coachId("C-5")
                .name("Tariq")
                .address("Center")
                .phone("0699887766")
                .status("Active")
                .build();
        Admin admin = new Admin("Manager", "admin@gym.com");

        assertThat(member).isInstanceOf(Notifiable.class).isInstanceOf(Payable.class).isInstanceOf(Exportable.class);
        assertThat(member).isNotInstanceOf(Authenticatable.class);

        assertThat(coach).isInstanceOf(Notifiable.class).isInstanceOf(Exportable.class);
        assertThat(coach).isNotInstanceOf(Payable.class).isNotInstanceOf(Authenticatable.class);

        assertThat(admin).isInstanceOf(Authenticatable.class).isInstanceOf(Notifiable.class);
        assertThat(admin).isNotInstanceOf(Payable.class).isNotInstanceOf(Exportable.class);

        assertThat(((Payable) member).priceAmount()).isEqualTo(450.0);
        assertThat(((Exportable) member).toExportRow()).containsEntry("Member ID", "M-10").containsEntry("Status", "Paid");
        assertThat(((Exportable) coach).toExportRow()).containsEntry("Coach ID", "C-5").containsEntry("Name", "Tariq");
        assertThat(((Authenticatable) admin).email()).isEqualTo("admin@gym.com");
    }
}
