def quick_sort_v1(arr):
    if len(arr) <= 1:
        return arr
    pivot = arr[0]
    left = [x for x in arr[1:] if x < pivot]
    right = [x for x in arr[1:] if x >= pivot]
    return quick_sort_v1(left) + [pivot] + quick_sort_v1(right)

# 示例
lst = [3, 6, 8, 10, 1, 2, 1]
print(quick_sort_v1(lst))

