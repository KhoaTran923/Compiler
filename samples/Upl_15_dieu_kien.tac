// biến:     a_1: int, b_1: int, dung_1: bool, i_1: int, n_1: int, k_1: int,
//           tiep_1: bool, m_1: int
// biến tạm: t1: bool, t2: int
        a_1 = 7
        b_1 = 7
        dung_1 = a_1 == b_1
        if a_1 <= 5 goto L1
        print 1
        goto L2
L1:
        print 0
L2:
        if 5 <= a_1 goto L3
        print 0
        goto L4
L3:
        print 2
L4:
        if a_1 < b_1 goto L5
        print 3
L5:
        if a_1 != b_1 goto L6
        print 4
L6:
        ifFalse dung_1 goto L7
        print 5
L7:
        if dung_1 != false goto L8
        print 0
        goto L9
L8:
        print 6
L9:
        i_1 = 0
L10:
        if 0 <= i_1 goto L11
        print 0
        i_1 = i_1 + 1
        goto L10
L11:
L12:
        print 7
        n_1 = 0
L13:
        n_1 = n_1 + 1
        t1 = 3 > n_1
        if dung_1 == t1 goto L13
        t2 = n_1 + 5
        print t2
        k_1 = 9
L14:
        if k_1 != 9 goto L15
        print k_1
        k_1 = k_1 + 1
        goto L14
L15:
        tiep_1 = true
        m_1 = 10
L16:
        ifFalse tiep_1 goto L17
        print m_1
        m_1 = m_1 + 1
        tiep_1 = 12 > m_1
        goto L16
L17:
L18:
        print m_1
        m_1 = m_1 + 1
        tiep_1 = 14 > m_1
        if tiep_1 goto L18
