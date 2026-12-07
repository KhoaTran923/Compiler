; Sinh bởi trình biên dịch UPL từ 17_vong_lap_lon.upl
.class public Upl_17_vong_lap_lon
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
    ; slot 1: tong_1 (int)
    ; slot 2: p_1 (int)
    ; slot 3: i_1 (int), k_1 (int)
    ; slot 4: t1 (int)
    ; tong_1 = 0
    iconst_0
    istore_1
    ; i_1 = 1
    iconst_1
    istore_3
L1:
    ; if 100000 < i_1 goto L2
    ldc 100000
    iload_3
    if_icmplt L2
    ; tong_1 = tong_1 + i_1
    iload_1
    iload_3
    iadd
    istore_1
    ; i_1 = i_1 + 1
    iload_3
    iconst_1
    iadd
    istore_3
    ; goto L1
    goto L1
L2:
    ; print tong_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_1
    invokevirtual java/io/PrintStream/println(I)V
    ; p_1 = 1
    iconst_1
    istore_2
    ; k_1 = 0
    iconst_0
    istore_3
L3:
    ; if 31 <= k_1 goto L4
    bipush 31
    iload_3
    if_icmple L4
    ; p_1 = p_1 * 2
    iload_2
    iconst_2
    imul
    istore_2
    ; k_1 = k_1 + 1
    iload_3
    iconst_1
    iadd
    istore_3
    ; goto L3
    goto L3
L4:
    ; print p_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_2
    invokevirtual java/io/PrintStream/println(I)V
    ; t1 = p_1 * 2
    iload_2
    iconst_2
    imul
    istore 4
    ; print t1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 4
    invokevirtual java/io/PrintStream/println(I)V
    return
.end method
