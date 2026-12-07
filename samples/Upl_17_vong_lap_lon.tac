// biến:     tong_1: int, i_1: int, p_1: int, k_1: int
// biến tạm: t1: int
        tong_1 = 0
        i_1 = 1
L1:
        if 100000 < i_1 goto L2
        tong_1 = tong_1 + i_1
        i_1 = i_1 + 1
        goto L1
L2:
        print tong_1
        p_1 = 1
        k_1 = 0
L3:
        if 31 <= k_1 goto L4
        p_1 = p_1 * 2
        k_1 = k_1 + 1
        goto L3
L4:
        print p_1
        t1 = p_1 * 2
        print t1
