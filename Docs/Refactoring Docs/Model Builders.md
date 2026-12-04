# Model Builders

A call to `new Member(...)` used to pass 13 values by position. With the builder, the JDBC mapper can name each value, and a test that needs a basic member can supply just the membership ID and name.

```java
Member member = Member.builder()
        .memberId("M-1")
        .name("Taylor")
        .build();
```

`Member` and `Coach` still require an ID and name when built. Form validators continue to handle checks such as a member's email format. This lets repositories load older rows with missing optional fields.

The payment processors now build `Receipt` values by naming the amount paid, total, and change. A receipt needs a transaction ID and payment method. The builder uses the current time when a timestamp is omitted.
