def pgcd(x, y):
    if y == 0:
        return x

    return pgcd(y, x % y)

a = pgcd(48, 18)
print(a)  # 6
