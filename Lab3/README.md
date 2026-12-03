# Lab 3 — Behavioral Design Patterns

See the [lab report](REPORT.md) for the UML diagrams, source excerpts, and test results.

## Run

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
