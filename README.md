# TMPS Laboratory Projects

| Field | Details |
| --- | --- |
| Student | Luchiciov Alexei |
| Group | FAF-241 |
| Course | Software Design Techniques and Mechanisms (TMPS) |
| Programming languages | Python (Labs 0–1), Java (Labs 2–3) |

This repository contains four laboratory works based on MiniShop, a small
console program that calculates order totals with delivery.

| Laboratory | Topic | Report | Code |
| --- | --- | --- | --- |
| **Laboratory 0** | Three SOLID principles | [Lab 0 report](Lab0/README.md) | [Lab 0 code](Lab0/main.py) |
| **Laboratory 1** | Creational design patterns | [Lab 1 report](Lab1/README.md) | [Lab 1 code](Lab1/main.py) |
| **Laboratory 2** | Structural design patterns | [Lab 2 report](Lab2/REPORT.md) | [Lab 2 code](Lab2/src/lab2/Main.java) |
| **Laboratory 3** | Behavioral design patterns | [Lab 3 report](Lab3/REPORT.md) | [Lab 3 code](Lab3/src/lab3/Main.java) |

## Laboratory 0

MiniShop calculates order totals with standard delivery, express delivery,
or free pickup. The code demonstrates SRP, OCP, and DIP.

Run it from the repository root:

```powershell
python Lab0/main.py
```

## Laboratory 1

The first laboratory builds on the same MiniShop project and demonstrates
the Builder, Factory Method, and Prototype patterns.

Run it from the repository root:

```powershell
python Lab1/main.py
```

## Laboratory 2

Composite groups items, Decorator adds delivery options, and Facade assembles
the order through the Java port of the builder from Lab 1. See the [Lab 2 run instructions](Lab2/README.md).

## Laboratory 3

Strategy chooses the discount, Command applies or undoes the change, and
Observer reports the updated total. See the [Lab 3 run instructions](Lab3/README.md).

Each laboratory has its own report and runnable program.
The `Example/` folder is excluded from this repository.
