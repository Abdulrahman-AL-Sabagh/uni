import matplotlib.pyplot as plt
import numpy as np


def f(x):
    return 1 - 2 * x


def g(x):
    return np.where(x < 0, x**2, -(x**2))


x = np.linspace(-2, 2, 50)
plt.plot(x, f(x), label="f(x)")
plt.plot(x, g(x), label="g(x)")
plt.plot(x, f(g(x)), label="f(g(x))")
plt.legend()

plt.axhline(0, color='black', linewidth=1)  # x-axis
plt.axvline(0, color='black', linewidth=1)  # y-axis

plt.legend()
plt.title("Function Graphs of f(x), g(x), and f(g(x))")
plt.xlabel("x")
plt.ylabel("y")

plt.show()
