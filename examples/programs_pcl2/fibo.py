def fibonacci(n):
    if n <= 1:
        return n

    f_n_1 = fibonacci(n-1)
    f_n_2 = fibonacci(n-2)
    return f_n_1 + f_n_2

print("Suite de Fibonacci")
print("------------------")

limit = 20
print("20 premiers nombres de Fibonacci :")

for i in range(limit):
    fib_value = fibonacci(i)
    print("F(")
    print(i)
    print(") = ")
    print(fib_value)
    print("")
