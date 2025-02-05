def f(alpha, b):
    for i in range(3):
        b = b // alpha[i]
    return b

x = f(1, -2)
print(x)  # 0
