// biến:     a_1: int, b_1: int, i_1: int, c_1: int
// biến tạm: (không có)
        a_1 = 0
        b_1 = 1
        i_1 = 0
L1:
        if 15 <= i_1 goto L2
        print a_1
        c_1 = a_1 + b_1
        a_1 = b_1
        b_1 = c_1
        i_1 = i_1 + 1
        goto L1
L2:
