# Dashboard Selection

The Law of Demeter calls for talking to immediate collaborators. Dashboard handlers now ask a selection helper for the selected member or coach. The helper owns the JavaFX selection model and row lookup. Payment handlers use the same approach for combo boxes.

`Member.priceAmount()` reads the member's stored price for payment selection. An empty, unreadable, or non-finite price produces no amount, and the dashboard reads the amount directly. The price test covers both zero and missing values.
