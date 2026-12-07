; Sinh bởi trình biên dịch UPL từ 10_fibonacci.upl
.class public Upl_10_fibonacci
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
    ; slot 1: a_1 (int)
    ; slot 2: b_1 (int)
    ; slot 3: i_1 (int)
    ; slot 4: c_1 (int)
    ; a_1 = 0
    iconst_0
    istore_1
    ; b_1 = 1
    iconst_1
    istore_2
    ; i_1 = 0
    iconst_0
    istore_3
L1:
    ; if 15 <= i_1 goto L2
    bipush 15
    iload_3
    if_icmple L2
    ; print a_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_1
    invokevirtual java/io/PrintStream/println(I)V
    ; c_1 = a_1 + b_1
    iload_1
    iload_2
    iadd
    istore 4
    ; a_1 = b_1
    iload_2
    istore_1
    ; b_1 = c_1
    iload 4
    istore_2
    ; i_1 = i_1 + 1
    iload_3
    iconst_1
    iadd
    istore_3
    ; goto L1
    goto L1
L2:
    return
.end method
