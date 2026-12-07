; Sinh bởi trình biên dịch UPL từ 09_bieu_thuc_bool.upl
.class public Upl_09_bieu_thuc_bool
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
    .limit locals 10
    ; slot 0: args
    ; slot 1: a_1 (int)
    ; slot 2: b_1 (int)
    ; slot 3: lon_1 (bool)
    ; slot 4: bang_1 (bool)
    ; slot 5: dem_1 (int)
    ; slot 6: du_1 (bool)
    ; slot 7: lonnhat_1 (int)
    ; slot 8: i_1 (int)
    ; slot 9: t1 (bool), t2 (bool), t3 (bool), t4 (int), t5 (int), t6 (int)
    ; a_1 = 5
    iconst_5
    istore_1
    ; b_1 = 3
    iconst_3
    istore_2
    ; lon_1 = a_1 > b_1
    iload_1
    iload_2
    if_icmpgt CMP1_TRUE
    iconst_0
    goto CMP1_END
CMP1_TRUE:
    iconst_1
CMP1_END:
    istore_3
    ; bang_1 = a_1 == b_1
    iload_1
    iload_2
    if_icmpeq CMP2_TRUE
    iconst_0
    goto CMP2_END
CMP2_TRUE:
    iconst_1
CMP2_END:
    istore 4
    ; print lon_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_3
    invokevirtual java/io/PrintStream/println(Z)V
    ; print bang_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 4
    invokevirtual java/io/PrintStream/println(Z)V
    ; t1 = lon_1 == bang_1
    iload_3
    iload 4
    if_icmpeq CMP3_TRUE
    iconst_0
    goto CMP3_END
CMP3_TRUE:
    iconst_1
CMP3_END:
    istore 9
    ; print t1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 9
    invokevirtual java/io/PrintStream/println(Z)V
    ; t2 = a_1 >= 5
    iload_1
    iconst_5
    if_icmpge CMP4_TRUE
    iconst_0
    goto CMP4_END
CMP4_TRUE:
    iconst_1
CMP4_END:
    istore 9
    ; t3 = t2 == true
    iload 9
    iconst_1
    if_icmpeq CMP5_TRUE
    iconst_0
    goto CMP5_END
CMP5_TRUE:
    iconst_1
CMP5_END:
    istore 9
    ; print t3
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 9
    invokevirtual java/io/PrintStream/println(Z)V
    ; ifFalse lon_1 goto L1
    iload_3
    ifeq L1
    ; print 1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_1
    invokevirtual java/io/PrintStream/println(I)V
L1:
    ; ifFalse bang_1 goto L2
    iload 4
    ifeq L2
    ; print 2
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_2
    invokevirtual java/io/PrintStream/println(I)V
    ; goto L3
    goto L3
L2:
    ; print 3
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_3
    invokevirtual java/io/PrintStream/println(I)V
L3:
    ; print 4
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_4
    invokevirtual java/io/PrintStream/println(I)V
L4:
    ; goto L5
    goto L5
    ; print 5
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_5
    invokevirtual java/io/PrintStream/println(I)V
    ; goto L6
    goto L6
L5:
    ; print 6
    getstatic java/lang/System/out Ljava/io/PrintStream;
    bipush 6
    invokevirtual java/io/PrintStream/println(I)V
L6:
    ; dem_1 = 0
    iconst_0
    istore 5
    ; du_1 = false
    iconst_0
    istore 6
L7:
    ; dem_1 = dem_1 + 1
    iload 5
    iconst_1
    iadd
    istore 5
    ; t4 = dem_1 * 2
    iload 5
    iconst_2
    imul
    istore 9
    ; du_1 = t4 >= 6
    iload 9
    bipush 6
    if_icmpge CMP6_TRUE
    iconst_0
    goto CMP6_END
CMP6_TRUE:
    iconst_1
CMP6_END:
    istore 6
    ; if du_1 == false goto L7
    iload 6
    iconst_0
    if_icmpeq L7
    ; print dem_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 5
    invokevirtual java/io/PrintStream/println(I)V
    ; i_1 = 0
    iconst_0
    istore 8
L8:
    ; ifFalse lon_1 goto L9
    iload_3
    ifeq L9
    ; print i_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 8
    invokevirtual java/io/PrintStream/println(I)V
    ; lon_1 = 2 > i_1
    iconst_2
    iload 8
    if_icmpgt CMP7_TRUE
    iconst_0
    goto CMP7_END
CMP7_TRUE:
    iconst_1
CMP7_END:
    istore_3
    ; i_1 = i_1 + 1
    iload 8
    iconst_1
    iadd
    istore 8
    ; goto L8
    goto L8
L9:
    ; lonnhat_1 = 2147483647
    ldc 2147483647
    istore 7
    ; t5 = lonnhat_1 + 1
    iload 7
    iconst_1
    iadd
    istore 9
    ; print t5
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 9
    invokevirtual java/io/PrintStream/println(I)V
    ; t6 = 65536 * 65536
    ldc 65536
    ldc 65536
    imul
    istore 9
    ; print t6
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 9
    invokevirtual java/io/PrintStream/println(I)V
    return
.end method
