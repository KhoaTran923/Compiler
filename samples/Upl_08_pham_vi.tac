// biến:     x_1: int, ok_1: bool, x_2: int, y_1: int, x_3: bool, i_1: int,
//           x_4: int, i_2: int, y_2: int, x_5: int
// biến tạm: t1: bool
        x_1 = 1
        ok_1 = true
        ifFalse ok_1 goto L1
        x_2 = 10
        x_2 = x_2 + 5
        print x_2
        y_1 = x_2 * 2
        print y_1
        goto L2
L1:
        x_3 = false
        print x_3
L2:
        print x_1
        i_1 = 0
L3:
        if 2 <= i_1 goto L4
        x_4 = i_1 + 100
        print x_4
        i_1 = i_1 + 1
        goto L3
L4:
        i_2 = 5
L5:
        if 7 <= i_2 goto L6
        print i_2
        i_2 = i_2 + 1
        goto L5
L6:
        y_2 = x_1 + 1
        print y_2
L7:
        x_5 = 7
        print x_5
        t1 = x_1 == 1
        print t1
