; Sinh bởi trình biên dịch UPL từ 05_comment_va_dinh_danh.upl
.class public Upl_05_comment_va_dinh_danh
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
    ; slot 1: x_1 (int)
    ; slot 2: y_1 (int)
    ; slot 3: abc123_1 (int)
    ; slot 4: Bien99_1 (int)
    ; slot 5: FEE_1 (int)
    ; slot 6: FALSE_1 (bool)
    ; slot 7: beginx_1 (int)
    ; slot 8: end1_1 (int)
    ; slot 9: iff_1 (bool)
    ; slot 10: t1 (int)
    ; x_1 = 0
    iconst_0
    istore_1
    ; y_1 = 0
    iconst_0
    istore_2
    ; abc123_1 = 1
    iconst_1
    istore_3
    ; Bien99_1 = 2
    iconst_2
    istore 4
    ; FEE_1 = 7
    bipush 7
    istore 5
    ; FALSE_1 = 1 > 2
    iconst_1
    iconst_2
    if_icmpgt CMP1_TRUE
    iconst_0
    goto CMP1_END
CMP1_TRUE:
    iconst_1
CMP1_END:
    istore 6
    ; beginx_1 = 3
    iconst_3
    istore 7
    ; end1_1 = 4
    iconst_4
    istore 8
    ; iff_1 = false
    iconst_0
    istore 9
    ; t1 = Bien99_1 * beginx_1
    iload 4
    iload 7
    imul
    istore 10
    ; x_1 = abc123_1 + t1
    iload_3
    iload 10
    iadd
    istore_1
    ; y_1 = x_1 + end1_1
    iload_1
    iload 8
    iadd
    istore_2
    ; print x_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_1
    invokevirtual java/io/PrintStream/println(I)V
    return
.end method
