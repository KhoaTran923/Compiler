; Sinh bởi trình biên dịch UPL từ 12_can_bac_hai.upl
.class public Upl_12_can_bac_hai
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
    .limit locals 6
    ; slot 0: args
    ; slot 1: i_1 (int)
    ; slot 2: n_1 (int)
    ; slot 3: k_1 (int)
    ; slot 4: t1 (int), t2 (int), t4 (int)
    ; slot 5: t3 (int)
    ; i_1 = 0
    iconst_0
    istore_1
L1:
    ; if 10 <= i_1 goto L4
    bipush 10
    iload_1
    if_icmple L4
    ; t1 = i_1 * i_1
    iload_1
    iload_1
    imul
    istore 4
    ; n_1 = t1 * i_1
    iload 4
    iload_1
    imul
    istore_2
    ; k_1 = 0
    iconst_0
    istore_3
L2:
    ; t2 = k_1 + 1
    iload_3
    iconst_1
    iadd
    istore 4
    ; t3 = k_1 + 1
    iload_3
    iconst_1
    iadd
    istore 5
    ; t4 = t2 * t3
    iload 4
    iload 5
    imul
    istore 4
    ; if n_1 < t4 goto L3
    iload_2
    iload 4
    if_icmplt L3
    ; k_1 = k_1 + 1
    iload_3
    iconst_1
    iadd
    istore_3
    ; goto L2
    goto L2
L3:
    ; print k_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_3
    invokevirtual java/io/PrintStream/println(I)V
    ; i_1 = i_1 + 1
    iload_1
    iconst_1
    iadd
    istore_1
    ; goto L1
    goto L1
L4:
    return
.end method
