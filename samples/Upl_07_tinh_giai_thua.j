; Sinh bởi trình biên dịch UPL từ 07_tinh_giai_thua.upl
.class public Upl_07_tinh_giai_thua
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
    .limit locals 5
    ; slot 0: args
    ; slot 1: n_1 (int)
    ; slot 2: gt_1 (int)
    ; slot 3: lon_1 (bool)
    ; slot 4: i_1 (int)
    ; n_1 = 10
    bipush 10
    istore_1
    ; gt_1 = 1
    iconst_1
    istore_2
    ; i_1 = 1
    iconst_1
    istore 4
L1:
    ; if n_1 < i_1 goto L2
    iload_1
    iload 4
    if_icmplt L2
    ; gt_1 = gt_1 * i_1
    iload_2
    iload 4
    imul
    istore_2
    ; print gt_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_2
    invokevirtual java/io/PrintStream/println(I)V
    ; i_1 = i_1 + 1
    iload 4
    iconst_1
    iadd
    istore 4
    ; goto L1
    goto L1
L2:
    ; lon_1 = gt_1 > 1000000
    iload_2
    ldc 1000000
    if_icmpgt CMP1_TRUE
    iconst_0
    goto CMP1_END
CMP1_TRUE:
    iconst_1
CMP1_END:
    istore_3
    ; if lon_1 != true goto L3
    iload_3
    iconst_1
    if_icmpne L3
    ; print 1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_1
    invokevirtual java/io/PrintStream/println(I)V
    ; goto L4
    goto L4
L3:
    ; print 0
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_0
    invokevirtual java/io/PrintStream/println(I)V
L4:
    return
.end method
