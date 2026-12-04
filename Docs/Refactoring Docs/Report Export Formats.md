# Report Export Formats

I applied the Open/Closed Principle from Lecture 4. In Lab 3, we added shipping options through a shared interface. I used the same idea here so each report format has its own implementation.

- I added `ReportExporter` as the shared interface and gave PDF, CSV, and Excel their own exporters. I added a registry so the service can look up a format by its file extension.
- I separated report preparation from saving. The existing report factory still chooses the member list, coach list, or payment receipt. The preview uses the registered exporters in its Save menu.
- I marked the CSV columns in the templates so exports contain headings and data rows. I aligned the member columns for Excel and passed the member ID as a parameter to the receipt query.

To use it, open a list or payment receipt, click **Save** in the preview, and choose PDF, CSV, or XLSX.

I ran the 14 Maven tests on Java 17. I checked all three formats for each report type and registered a test format to verify that the service can use it.
