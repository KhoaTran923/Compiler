; Sinh bởi trình biên dịch UPL từ 11_so_nguyen_to.upl
.class public Upl_11_so_nguyen_to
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
    ; slot 1: n_1 (int)
    ; slot 2: hopSo_1 (bool)
    ; slot 3: i_1 (int)
    ; slot 4: j_1 (int)
    ; slot 5: t1 (int), t2 (int)
    ; n_1 = 2
    iconst_2
    istore_1
L1:
    ; if 50 <= n_1 goto L8
    bipush 50
    iload_1
    if_icmple L8
    ; hopSo_1 = false
    iconst_0
    istore_2
    ; i_1 = 2
    iconst_2
    istore_3
L2:
    ; if n_1 <= i_1 goto L6
    iload_1
    iload_3
    if_icmple L6
    ; j_1 = i_1
    iload_3
    istore 4
L3:
    ; t1 = i_1 * j_1
    iload_3
    iload 4
    imul
    istore 5
    ; if n_1 < t1 goto L5
    iload_1
    iload 5
    if_icmplt L5
    ; t2 = i_1 * j_1
    iload_3
    iload 4
    imul
    istore 5
    ; if t2 != n_1 goto L4
    iload 5
    iload_1
    if_icmpne L4
    ; hopSo_1 = true
    iconst_1
    istore_2
L4:
    ; j_1 = j_1 + 1
    iload 4
    iconst_1
    iadd
    istore 4
    ; goto L3
    goto L3
L5:
    ; i_1 = i_1 + 1
    iload_3
    iconst_1
    iadd
    istore_3
    ; goto L2
    goto L2
L6:
    ; if hopSo_1 != false goto L7
    iload_2
    iconst_0
    if_icmpne L7
    ; print n_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_1
    invokevirtual java/io/PrintStream/println(I)V
L7:
    ; n_1 = n_1 + 1
    iload_1
    iconst_1
    iadd
    istore_1
    ; goto L1
    goto L1
L8:
    return
.end method
