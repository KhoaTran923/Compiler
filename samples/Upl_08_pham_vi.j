; Sinh bởi trình biên dịch UPL từ 08_pham_vi.upl
.class public Upl_08_pham_vi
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
    .limit locals 7
    ; slot 0: args
    ; slot 1: x_1 (int)
    ; slot 2: ok_1 (bool)
    ; slot 3: y_2 (int)
    ; slot 4: x_2 (int), x_3 (bool), i_1 (int), i_2 (int), x_5 (int)
    ; slot 5: y_1 (int), x_4 (int)
    ; slot 6: t1 (bool)
    ; x_1 = 1
    iconst_1
    istore_1
    ; ok_1 = true
    iconst_1
    istore_2
    ; ifFalse ok_1 goto L1
    iload_2
    ifeq L1
    ; x_2 = 10
    bipush 10
    istore 4
    ; x_2 = x_2 + 5
    iload 4
    iconst_5
    iadd
    istore 4
    ; print x_2
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 4
    invokevirtual java/io/PrintStream/println(I)V
    ; y_1 = x_2 * 2
    iload 4
    iconst_2
    imul
    istore 5
    ; print y_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 5
    invokevirtual java/io/PrintStream/println(I)V
    ; goto L2
    goto L2
L1:
    ; x_3 = false
    iconst_0
    istore 4
    ; print x_3
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 4
    invokevirtual java/io/PrintStream/println(Z)V
L2:
    ; print x_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_1
    invokevirtual java/io/PrintStream/println(I)V
    ; i_1 = 0
    iconst_0
    istore 4
L3:
    ; if 2 <= i_1 goto L4
    iconst_2
    iload 4
    if_icmple L4
    ; x_4 = i_1 + 100
    iload 4
    bipush 100
    iadd
    istore 5
    ; print x_4
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 5
    invokevirtual java/io/PrintStream/println(I)V
    ; i_1 = i_1 + 1
    iload 4
    iconst_1
    iadd
    istore 4
    ; goto L3
    goto L3
L4:
    ; i_2 = 5
    iconst_5
    istore 4
L5:
    ; if 7 <= i_2 goto L6
    bipush 7
    iload 4
    if_icmple L6
    ; print i_2
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 4
    invokevirtual java/io/PrintStream/println(I)V
    ; i_2 = i_2 + 1
    iload 4
    iconst_1
    iadd
    istore 4
    ; goto L5
    goto L5
L6:
    ; y_2 = x_1 + 1
    iload_1
    iconst_1
    iadd
    istore_3
    ; print y_2
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_3
    invokevirtual java/io/PrintStream/println(I)V
L7:
    ; x_5 = 7
    bipush 7
    istore 4
    ; print x_5
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 4
    invokevirtual java/io/PrintStream/println(I)V
    ; t1 = x_1 == 1
    iload_1
    iconst_1
    if_icmpeq CMP1_TRUE
    iconst_0
    goto CMP1_END
CMP1_TRUE:
    iconst_1
CMP1_END:
    istore 6
    ; print t1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 6
    invokevirtual java/io/PrintStream/println(Z)V
    return
.end method
