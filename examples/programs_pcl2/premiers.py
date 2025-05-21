def is_prime(k):
    if k <= 1:
        return 0

    for i in range(k):
        if i > 1:
            if (k % i) == 0:
                return 0

    return 1

def print_primes(n):
    for i in range(n):
        print(i)
        if (is_prime(i)) == 0:
            print(" n'est pas premier :(\n")
        else:
            print(" est premier :D\n")
    return 0

print_primes(100)
