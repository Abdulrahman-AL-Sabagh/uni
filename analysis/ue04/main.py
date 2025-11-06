import numpy as np
import matplotlib.pyplot as plt

n = np.arange(1, 21)
a_n = 1 + n**4 * np.sin(n) * np.exp(-n)
print(a_n)
plt.plot(n, a_n, 'o-', label='a_n')
plt.axhline(1, color='r', linestyle='--', label='Grenzwert a = 1')
plt.xlabel('n')
plt.ylabel('a_n')
plt.legend()
plt.title('Folge a_n = 1 + n^4 * sin(n) * exp(-n)')

plt.show()


eps_values = [1, 0.1, 0.01]
for eps in eps_values:
    # A ist der Grenzwert Somit a_n - 1
    # +1, weil Computers bei 0 Starten und Mathematiker bei 1
    N_eps = np.min(np.where(np.abs(a_n - 1) < eps)) + 1
    print(f"Für ε = {eps}: kleinster N_ε = {N_eps}")
