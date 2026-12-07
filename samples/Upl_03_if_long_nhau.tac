// biến:     diem_1: int, dat_1: bool
// biến tạm: (không có)
        diem_1 = 75
        dat_1 = diem_1 >= 50
        ifFalse dat_1 goto L5
        if diem_1 < 80 goto L1
        print 1
        goto L4
L1:
        if diem_1 < 65 goto L2
        print 2
        goto L3
L2:
        print 3
L3:
L4:
        goto L6
L5:
        print 0
L6:
        if diem_1 != 100 goto L7
L7:
