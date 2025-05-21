def f(alpha, b):
    for i in range(3):
        b = b // alpha[i]
    return b

for i in range(1, 4):
    i = i + 1

x = f(1, -2)
print(x)  # 0
