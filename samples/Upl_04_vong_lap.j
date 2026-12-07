; Sinh bởi trình biên dịch UPL từ 04_vong_lap.upl
.class public Upl_04_vong_lap
.super java/lang/Object

.method public <init>()V
    .limit stack 1
    .limit locals 1
    aload_0
    invokespecial java/lang/Object/<init>()V
    return
.end method

.method public static main([Ljava/lang/String;)V
    .limit stack 2
    .limit locals 8
    ; slot 0: args
    ; slot 1: tong_1 (int)
    ; slot 2: i_1 (int)
    ; slot 3: n_1 (int)
    ; slot 4: chay_1 (bool)
    ; slot 5: k_1 (int), x1_1 (int)
    ; slot 6: y1_1 (int)
    ; slot 7: t1 (int), t2 (int), t3 (int)
    ; tong_1 = 0
    iconst_0
    istore_1
    ; i_1 = 0
    iconst_0
    istore_2
L1:
    ; tong_1 = tong_1 + i_1
    iload_1
    iload_2
    iadd
    istore_1
    ; i_1 = i_1 + 1
    iload_2
    iconst_1
    iadd
    istore_2
    ; if 10 > i_1 goto L1
    bipush 10
    iload_2
    if_icmpgt L1
    ; print tong_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_1
    invokevirtual java/io/PrintStream/println(I)V
    ; k_1 = 0
    iconst_0
    istore 5
L2:
    ; if 5 <= k_1 goto L3
    iconst_5
    iload 5
    if_icmple L3
    ; t1 = k_1 * k_1
    iload 5
    iload 5
    imul
    istore 7
    ; print t1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 7
    invokevirtual java/io/PrintStream/println(I)V
    ; k_1 = k_1 + 1
    iload 5
    iconst_1
    iadd
    istore 5
    ; goto L2
    goto L2
L3:
    ; n_1 = 3
    iconst_3
    istore_3
    ; n_1 = 1
    iconst_1
    istore_3
L4:
    ; if 100 <= n_1 goto L5
    bipush 100
    iload_3
    if_icmple L5
    ; print n_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_3
    invokevirtual java/io/PrintStream/println(I)V
    ; n_1 = n_1 * 2
    iload_3
    iconst_2
    imul
    istore_3
    ; goto L4
    goto L4
L5:
    ; chay_1 = true
    iconst_1
    istore 4
L6:
    ; ifFalse chay_1 goto L7
    iload 4
    ifeq L7
    ; chay_1 = false
    iconst_0
    istore 4
    ; goto L6
    goto L6
L7:
    ; x1_1 = 0
    iconst_0
    istore 5
L8:
    ; if 3 <= x1_1 goto L10
    iconst_3
    iload 5
    if_icmple L10
    ; y1_1 = 0
    iconst_0
    istore 6
L9:
    ; t2 = x1_1 * 10
    iload 5
    bipush 10
    imul
    istore 7
    ; t3 = t2 + y1_1
    iload 7
    iload 6
    iadd
    istore 7
    ; print t3
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 7
    invokevirtual java/io/PrintStream/println(I)V
    ; y1_1 = y1_1 + 1
    iload 6
    iconst_1
    iadd
    istore 6
    ; if 3 > y1_1 goto L9
    iconst_3
    iload 6
    if_icmpgt L9
    ; x1_1 = x1_1 + 1
    iload 5
    iconst_1
    iadd
    istore 5
    ; goto L8
    goto L8
L10:
    return
.end method
