// biến:     n_1: int, hopSo_1: bool, i_1: int, j_1: int
// biến tạm: t1: int, t2: int
        n_1 = 2
L1:
        if 50 <= n_1 goto L8
        hopSo_1 = false
        i_1 = 2
L2:
        if n_1 <= i_1 goto L6
        j_1 = i_1
L3:
        t1 = i_1 * j_1
        if n_1 < t1 goto L5
        t2 = i_1 * j_1
        if t2 != n_1 goto L4
        hopSo_1 = true
L4:
        j_1 = j_1 + 1
        goto L3
L5:
        i_1 = i_1 + 1
        goto L2
L6:
        if hopSo_1 != false goto L7
        print n_1
L7:
        n_1 = n_1 + 1
        goto L1
L8:
