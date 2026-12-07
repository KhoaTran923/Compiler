; Sinh bởi trình biên dịch UPL từ 03_if_long_nhau.upl
.class public Upl_03_if_long_nhau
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
    .limit locals 3
    ; slot 0: args
    ; slot 1: diem_1 (int)
    ; slot 2: dat_1 (bool)
    ; diem_1 = 75
    bipush 75
    istore_1
    ; dat_1 = diem_1 >= 50
    iload_1
    bipush 50
    if_icmpge CMP1_TRUE
    iconst_0
    goto CMP1_END
CMP1_TRUE:
    iconst_1
CMP1_END:
    istore_2
    ; ifFalse dat_1 goto L5
    iload_2
    ifeq L5
    ; if diem_1 < 80 goto L1
    iload_1
    bipush 80
    if_icmplt L1
    ; print 1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_1
    invokevirtual java/io/PrintStream/println(I)V
    ; goto L4
    goto L4
L1:
    ; if diem_1 < 65 goto L2
    iload_1
    bipush 65
    if_icmplt L2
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
L4:
    ; goto L6
    goto L6
L5:
    ; print 0
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_0
    invokevirtual java/io/PrintStream/println(I)V
L6:
    ; if diem_1 != 100 goto L7
    iload_1
    bipush 100
    if_icmpne L7
L7:
    return
.end method
