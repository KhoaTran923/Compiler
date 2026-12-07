// biến:     tong_1: int, i_1: int, k_1: int, n_1: int, chay_1: bool,
//           x1_1: int, y1_1: int
// biến tạm: t1: int, t2: int, t3: int
        tong_1 = 0
        i_1 = 0
L1:
        tong_1 = tong_1 + i_1
        i_1 = i_1 + 1
        if 10 > i_1 goto L1
        print tong_1
        k_1 = 0
L2:
        if 5 <= k_1 goto L3
        t1 = k_1 * k_1
        print t1
        k_1 = k_1 + 1
        goto L2
L3:
        n_1 = 3
        n_1 = 1
L4:
        if 100 <= n_1 goto L5
        print n_1
        n_1 = n_1 * 2
        goto L4
L5:
        chay_1 = true
L6:
        ifFalse chay_1 goto L7
        chay_1 = false
        goto L6
L7:
        x1_1 = 0
L8:
        if 3 <= x1_1 goto L10
        y1_1 = 0
L9:
        t2 = x1_1 * 10
        t3 = t2 + y1_1
        print t3
        y1_1 = y1_1 + 1
        if 3 > y1_1 goto L9
        x1_1 = x1_1 + 1
        goto L8
L10:
