// biến:     x_1: int, b_1: bool, i_1: int, dem_1: int, lap_1: int,
//           daIn_1: bool
// biến tạm: (không có)
        x_1 = 0
        b_1 = false
        print x_1
        print b_1
        i_1 = 0
L1:
        if 3 <= i_1 goto L2
        dem_1 = 0
        dem_1 = dem_1 + 1
        print dem_1
        i_1 = i_1 + 1
        goto L1
L2:
        lap_1 = 0
L3:
        daIn_1 = false
        ifFalse daIn_1 goto L4
        print 99
L4:
        daIn_1 = true
        lap_1 = lap_1 + 1
        if 3 > lap_1 goto L3
        print x_1
        print lap_1
        b_1 = true
        print b_1
