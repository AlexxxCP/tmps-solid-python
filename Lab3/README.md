# Lab 3 — Behavioral Design Patterns

See the [lab report](REPORT.md) for the UML diagrams, source excerpts, and test results.

[Download the PDF report](Lab3_Report_Luchiciov_Alexei.pdf)

## Pattern folders

| Pattern | Files to open |
| --- | --- |
| Strategy | [Discount.java](src/lab3/strategy/Discount.java), [NoDiscount.java](src/lab3/strategy/NoDiscount.java), [TenPercentDiscount.java](src/lab3/strategy/TenPercentDiscount.java) |
| Observer | [PriceObserver.java](src/lab3/observer/PriceObserver.java), [PriceDisplay.java](src/lab3/observer/PriceDisplay.java), [PriceHistory.java](src/lab3/observer/PriceHistory.java) |
| Command | [ChangeDiscount.java](src/lab3/command/ChangeDiscount.java), [Command.java](src/lab3/command/Command.java), [CheckoutActions.java](src/lab3/command/CheckoutActions.java) |

[OrderPricing.java](src/lab3/domain/OrderPricing.java) connects all three patterns.

## Build and run

Use a JDK, such as JDK 21. From the repository root in PowerShell,
compile the Java sources for both labs. Lab 3 reuses Lab 2 classes.

~~~powershell
$sources = Get-ChildItem Lab2,Lab3 -Recurse -Filter *.java | ForEach-Object FullName
javac -d out $sources
java -cp out lab3.Main
~~~

Pass `none` to run without a discount.

~~~powershell
java -cp out lab3.Main none
~~~

## Example Output

~~~text
Starting total: 330 MDL
Applying discount option: 10
Current total: 297 MDL
Undoing the discount change
Current total: 330 MDL
Recorded totals: [297, 330]
~~~

## Run the Tests

~~~powershell
java -cp out lab3.PatternTests
~~~
