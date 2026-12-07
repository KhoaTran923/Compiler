; Sinh bởi trình biên dịch UPL từ 14_gia_tri_mac_dinh.upl
.class public Upl_14_gia_tri_mac_dinh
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
    ; slot 1: x_1 (int)
    ; slot 2: b_1 (bool)
    ; slot 3: lap_1 (int)
    ; slot 4: i_1 (int), daIn_1 (bool)
    ; slot 5: dem_1 (int)
    ; x_1 = 0
    iconst_0
    istore_1
    ; b_1 = false
    iconst_0
    istore_2
    ; print x_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_1
    invokevirtual java/io/PrintStream/println(I)V
    ; print b_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_2
    invokevirtual java/io/PrintStream/println(Z)V
    ; i_1 = 0
    iconst_0
    istore 4
L1:
    ; if 3 <= i_1 goto L2
    iconst_3
    iload 4
    if_icmple L2
    ; dem_1 = 0
    iconst_0
    istore 5
    ; dem_1 = dem_1 + 1
    iload 5
    iconst_1
    iadd
    istore 5
    ; print dem_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 5
    invokevirtual java/io/PrintStream/println(I)V
    ; i_1 = i_1 + 1
    iload 4
    iconst_1
    iadd
    istore 4
    ; goto L1
    goto L1
L2:
    ; lap_1 = 0
    iconst_0
    istore_3
L3:
    ; daIn_1 = false
    iconst_0
    istore 4
    ; ifFalse daIn_1 goto L4
    iload 4
    ifeq L4
    ; print 99
    getstatic java/lang/System/out Ljava/io/PrintStream;
    bipush 99
    invokevirtual java/io/PrintStream/println(I)V
L4:
    ; daIn_1 = true
    iconst_1
    istore 4
    ; lap_1 = lap_1 + 1
    iload_3
    iconst_1
    iadd
    istore_3
    ; if 3 > lap_1 goto L3
    iconst_3
    iload_3
    if_icmpgt L3
    ; print x_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_1
    invokevirtual java/io/PrintStream/println(I)V
    ; print lap_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_3
    invokevirtual java/io/PrintStream/println(I)V
    ; b_1 = true
    iconst_1
    istore_2
    ; print b_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload_2
    invokevirtual java/io/PrintStream/println(Z)V
    return
.end method
