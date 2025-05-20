def fact(x):
    if x == 0:
        return 1

    fact_x_1 = fact(x-1)

    return fact_x_1*x

def bino(k, n):
    fact_n = fact(n)
    fact_k = fact(k)
    fact_n_k = fact(n-k)
    return fact_n//(fact_n_k*fact_k)

a = bino(4, 10)
print(a)
