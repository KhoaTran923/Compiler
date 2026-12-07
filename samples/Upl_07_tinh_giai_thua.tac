// biến:     n_1: int, gt_1: int, i_1: int, lon_1: bool
// biến tạm: (không có)
        n_1 = 10
        gt_1 = 1
        i_1 = 1
L1:
        if n_1 < i_1 goto L2
        gt_1 = gt_1 * i_1
        print gt_1
        i_1 = i_1 + 1
        goto L1
L2:
        lon_1 = gt_1 > 1000000
        if lon_1 != true goto L3
        print 1
        goto L4
L3:
        print 0
L4:
