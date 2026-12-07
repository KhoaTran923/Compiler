// biến:     i_1: int, n_1: int, k_1: int
// biến tạm: t1: int, t2: int, t3: int, t4: int
        i_1 = 0
L1:
        if 10 <= i_1 goto L4
        t1 = i_1 * i_1
        n_1 = t1 * i_1
        k_1 = 0
L2:
        t2 = k_1 + 1
        t3 = k_1 + 1
        t4 = t2 * t3
        if n_1 < t4 goto L3
        k_1 = k_1 + 1
        goto L2
L3:
        print k_1
        i_1 = i_1 + 1
        goto L1
L4:
