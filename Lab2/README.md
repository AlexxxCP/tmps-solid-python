# Lab 2 — Structural Design Patterns

See the [lab report](REPORT.md) for the UML diagrams, source excerpts, and test results.

[Download the PDF report](Lab2_Report_Luchiciov_Alexei.pdf)

## Pattern folders

| Pattern | Files to open |
| --- | --- |
| Composite | [Bundle.java](src/lab2/composite/Bundle.java), [CartEntry.java](src/lab2/composite/CartEntry.java), [Item.java](src/lab2/composite/Item.java) |
| Decorator | [DeliveryDecorator.java](src/lab2/decorator/DeliveryDecorator.java), [InsuredDelivery.java](src/lab2/decorator/InsuredDelivery.java), [GiftWrappedDelivery.java](src/lab2/decorator/GiftWrappedDelivery.java) |
| Facade | [Checkout.java](src/lab2/facade/Checkout.java) |

The shared order and delivery classes are in [domain](src/lab2/domain).

## Build and run

Use a JDK, such as JDK 21. From the repository root in PowerShell,
compile the Java sources for both labs. Lab 3 reuses Lab 2 classes.

~~~powershell
$sources = Get-ChildItem Lab2,Lab3 -Recurse -Filter *.java | ForEach-Object FullName
javac -d out $sources
java -cp out lab2.Main
~~~

## Example Output

~~~text
Standard delivery: 330 MDL
Express with insurance and gift wrap: 375 MDL
Free pickup: 300 MDL
~~~

## Run the Tests

~~~powershell
java -cp out lab2.PatternTests
~~~
