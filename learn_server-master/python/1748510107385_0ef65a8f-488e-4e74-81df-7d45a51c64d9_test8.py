def hanoi_v7(n, source, auxiliary, target):
    if n == 1:
        yield (source, target)
    else:
        yield from hanoi_v7(n-1, source, target, auxiliary)
        yield (source, target)
        yield from hanoi_v7(n-1, auxiliary, source, target)

# 示例
for move in hanoi_v7(3, 'A', 'B', 'C'):
    print(f"Move from {move[0]} to {move[1]}")
