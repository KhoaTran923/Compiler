// biến:     a_1: int, b_1: int, lon_1: bool, bang_1: bool, dem_1: int,
//           du_1: bool, i_1: int, lonnhat_1: int
// biến tạm: t1: bool, t2: bool, t3: bool, t4: int, t5: int, t6: int
        a_1 = 5
        b_1 = 3
        lon_1 = a_1 > b_1
        bang_1 = a_1 == b_1
        print lon_1
        print bang_1
        t1 = lon_1 == bang_1
        print t1
        t2 = a_1 >= 5
        t3 = t2 == true
        print t3
        ifFalse lon_1 goto L1
        print 1
L1:
        ifFalse bang_1 goto L2
        print 2
        goto L3
L2:
        print 3
L3:
        print 4
L4:
        goto L5
        print 5
        goto L6
L5:
        print 6
L6:
        dem_1 = 0
        du_1 = false
L7:
        dem_1 = dem_1 + 1
        t4 = dem_1 * 2
        du_1 = t4 >= 6
        if du_1 == false goto L7
        print dem_1
        i_1 = 0
L8:
        ifFalse lon_1 goto L9
        print i_1
        lon_1 = 2 > i_1
        i_1 = i_1 + 1
        goto L8
L9:
        lonnhat_1 = 2147483647
        t5 = lonnhat_1 + 1
        print t5
        t6 = 65536 * 65536
        print t6
