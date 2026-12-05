package gym3.adapter;

import java.util.UUID;

public class ExternalPaymentGateway {

    public record ChargeResult(boolean approved, String referenceId, String statusText) {
    }

    public ChargeResult chargeInCents(String customerRef, long amountCents) {
        if (customerRef == null || customerRef.isBlank() || amountCents <= 0) {
            return new ChargeResult(false, "ERR-" + shortId(), "Declined");
        }
        return new ChargeResult(true, "GW-" + shortId(), "Approved");
    }

    private String shortId() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
