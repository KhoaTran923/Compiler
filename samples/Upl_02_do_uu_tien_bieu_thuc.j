; Sinh bởi trình biên dịch UPL từ 02_do_uu_tien_bieu_thuc.upl
.class public Upl_02_do_uu_tien_bieu_thuc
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
    .limit locals 11
    ; slot 0: args
    ; slot 1: a_1 (int)
    ; slot 2: b_1 (int)
    ; slot 3: c_1 (int)
    ; slot 4: d_1 (int)
    ; slot 5: e_1 (bool)
    ; slot 6: f_1 (bool)
    ; slot 7: g_1 (bool)
    ; slot 8: h_1 (int)
    ; slot 9: t1 (int), t2 (int), t3 (int), t4 (int), t5 (int), t7 (bool), t9 (int), t10 (int), t11 (int)
    ; slot 10: t6 (int), t8 (bool)
    ; t1 = 2 * 3
    iconst_2
    iconst_3
    imul
    istore 9
    ; a_1 = 1 + t1
    iconst_1
    iload 9
    iadd
    istore_1
    ; t2 = 1 + 2
    iconst_1
    iconst_2
    iadd
    istore 9
    ; b_1 = t2 * 3
    iload 9
    iconst_3
    imul
    istore_2
    ; t3 = 1 + 2
    iconst_1
    iconst_2
    iadd
    istore 9
    ; c_1 = t3 + 3
    iload 9
    iconst_3
    iadd
    istore_3
    ; t4 = 2 * 3
    iconst_2
    iconst_3
    imul
    istore 9
    ; d_1 = t4 * 4
    iload 9
    iconst_4
    imul
    istore 4
    ; t5 = a_1 + 1
    iload_1
    iconst_1
    iadd
    istore 9
    ; t6 = b_1 * 2
    iload_2
    iconst_2
    imul
    istore 10
    ; e_1 = t5 > t6
    iload 9
    iload 10
    if_icmpgt CMP1_TRUE
    iconst_0
    goto CMP1_END
CMP1_TRUE:
    iconst_1
CMP1_END:
    istore 5
    ; t7 = a_1 >= b_1
    iload_1
    iload_2
    if_icmpge CMP2_TRUE
    iconst_0
    goto CMP2_END
CMP2_TRUE:
    iconst_1
CMP2_END:
    istore 9
    ; t8 = c_1 > d_1
    iload_3
    iload 4
    if_icmpgt CMP3_TRUE
    iconst_0
    goto CMP3_END
CMP3_TRUE:
    iconst_1
CMP3_END:
    istore 10
    ; f_1 = t7 == t8
    iload 9
    iload 10
    if_icmpeq CMP4_TRUE
    iconst_0
    goto CMP4_END
CMP4_TRUE:
    iconst_1
CMP4_END:
    istore 6
    ; g_1 = true == false
    iconst_1
    iconst_0
    if_icmpeq CMP5_TRUE
    iconst_0
    goto CMP5_END
CMP5_TRUE:
    iconst_1
CMP5_END:
    istore 7
    ; h_1 = a_1
    iload_1
    istore 8
    ; t9 = b_1 + c_1
    iload_2
    iload_3
    iadd
    istore 9
    ; t10 = a_1 * t9
    iload_1
    iload 9
    imul
    istore 9
    ; t11 = t10 * d_1
    iload 9
    iload 4
    imul
    istore 9
    ; print t11
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 9
    invokevirtual java/io/PrintStream/println(I)V
    return
.end method
