; Sinh bởi trình biên dịch UPL từ 13_hang_so.upl
.class public Upl_13_hang_so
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
    .limit locals 2
    ; slot 0: args
    ; slot 1: t1 (int), t2 (int)
    ; print 5
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_5
    invokevirtual java/io/PrintStream/println(I)V
    ; print 6
    getstatic java/lang/System/out Ljava/io/PrintStream;
    bipush 6
    invokevirtual java/io/PrintStream/println(I)V
    ; print 127
    getstatic java/lang/System/out Ljava/io/PrintStream;
    bipush 127
    invokevirtual java/io/PrintStream/println(I)V
    ; print 128
    getstatic java/lang/System/out Ljava/io/PrintStream;
    sipush 128
    invokevirtual java/io/PrintStream/println(I)V
    ; print 32767
    getstatic java/lang/System/out Ljava/io/PrintStream;
    sipush 32767
    invokevirtual java/io/PrintStream/println(I)V
    ; print 32768
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc 32768
    invokevirtual java/io/PrintStream/println(I)V
    ; print 2147483647
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc 2147483647
    invokevirtual java/io/PrintStream/println(I)V
    ; t1 = 2147483647 + 1
    ldc 2147483647
    iconst_1
    iadd
    istore_1
    ; print t1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_1
    invokevirtual java/io/PrintStream/println(I)V
    ; t2 = 0 * 2147483647
    iconst_0
    ldc 2147483647
    imul
    istore_1
    ; print t2
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_1
    invokevirtual java/io/PrintStream/println(I)V
    ; print 1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_1
    invokevirtual java/io/PrintStream/println(I)V
    return
.end method
