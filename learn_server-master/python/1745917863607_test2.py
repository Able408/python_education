def hanoi_v1(n, source, auxiliary, target):
    if n == 1:
        print(f"Move disk 1 from {source} to {target}")
    else:
        hanoi_v1(n-1, source, target, auxiliary)
        print(f"Move disk {n} from {source} to {target}")
        hanoi_v1(n-1, auxiliary, source, target)

hanoi_v1(3, 'A', 'B', 'C')
