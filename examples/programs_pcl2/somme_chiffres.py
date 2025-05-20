def sum_digits(n):
    if n == 0:
        return 0

    s = sum_digits(n // 10)
    return s + (n % 10)

print(sum_digits(12345))  # 15
