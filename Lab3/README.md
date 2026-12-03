# Lab 3 — Behavioral Design Patterns

See the [lab report](REPORT.md) for the UML diagrams, source excerpts, and test results.

## Run

Use Python 3.9 or later. Run these commands from the repository root.
The program uses only the standard library and needs no build step.

~~~powershell
python -m Lab3.main
python -m Lab3.main --discount none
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
python -m unittest -v Lab3.test_patterns
~~~
