package gym3.model.domain;

public interface Payable {
    String accountId();

    String getDisplayName();

    Double priceAmount();

    String status();
}
