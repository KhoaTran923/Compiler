; Sinh bởi trình biên dịch UPL từ 15_dieu_kien.upl
.class public Upl_15_dieu_kien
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
    .limit locals 9
    ; slot 0: args
    ; slot 1: a_1 (int)
    ; slot 2: b_1 (int)
    ; slot 3: dung_1 (bool)
    ; slot 4: n_1 (int)
    ; slot 5: tiep_1 (bool)
    ; slot 6: m_1 (int)
    ; slot 7: i_1 (int), k_1 (int)
    ; slot 8: t1 (bool), t2 (int)
    ; a_1 = 7
    bipush 7
    istore_1
    ; b_1 = 7
    bipush 7
    istore_2
    ; dung_1 = a_1 == b_1
    iload_1
    iload_2
    if_icmpeq CMP1_TRUE
    iconst_0
    goto CMP1_END
CMP1_TRUE:
    iconst_1
CMP1_END:
    istore_3
    ; if a_1 <= 5 goto L1
    iload_1
    iconst_5
    if_icmple L1
    ; print 1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_1
    invokevirtual java/io/PrintStream/println(I)V
    ; goto L2
    goto L2
L1:
    ; print 0
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_0
    invokevirtual java/io/PrintStream/println(I)V
L2:
    ; if 5 <= a_1 goto L3
    iconst_5
    iload_1
    if_icmple L3
    ; print 0
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_0
    invokevirtual java/io/PrintStream/println(I)V
    ; goto L4
    goto L4
L3:
    ; print 2
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_2
    invokevirtual java/io/PrintStream/println(I)V
L4:
    ; if a_1 < b_1 goto L5
    iload_1
    iload_2
    if_icmplt L5
    ; print 3
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_3
    invokevirtual java/io/PrintStream/println(I)V
L5:
    ; if a_1 != b_1 goto L6
    iload_1
    iload_2
    if_icmpne L6
    ; print 4
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_4
    invokevirtual java/io/PrintStream/println(I)V
L6:
    ; ifFalse dung_1 goto L7
    iload_3
    ifeq L7
    ; print 5
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_5
    invokevirtual java/io/PrintStream/println(I)V
L7:
    ; if dung_1 != false goto L8
    iload_3
    iconst_0
    if_icmpne L8
    ; print 0
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_0
    invokevirtual java/io/PrintStream/println(I)V
    ; goto L9
    goto L9
L8:
    ; print 6
    getstatic java/lang/System/out Ljava/io/PrintStream;
    bipush 6
    invokevirtual java/io/PrintStream/println(I)V
L9:
    ; i_1 = 0
    iconst_0
    istore 7
L10:
    ; if 0 <= i_1 goto L11
    iconst_0
    iload 7
    if_icmple L11
    ; print 0
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iconst_0
    invokevirtual java/io/PrintStream/println(I)V
    ; i_1 = i_1 + 1
    iload 7
    iconst_1
    iadd
    istore 7
    ; goto L10
    goto L10
L11:
L12:
    ; print 7
    getstatic java/lang/System/out Ljava/io/PrintStream;
    bipush 7
    invokevirtual java/io/PrintStream/println(I)V
    ; n_1 = 0
    iconst_0
    istore 4
L13:
    ; n_1 = n_1 + 1
    iload 4
    iconst_1
    iadd
    istore 4
    ; t1 = 3 > n_1
    iconst_3
    iload 4
    if_icmpgt CMP2_TRUE
    iconst_0
    goto CMP2_END
CMP2_TRUE:
    iconst_1
CMP2_END:
    istore 8
    ; if dung_1 == t1 goto L13
    iload_3
    iload 8
    if_icmpeq L13
    ; t2 = n_1 + 5
    iload 4
    iconst_5
    iadd
    istore 8
    ; print t2
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 8
    invokevirtual java/io/PrintStream/println(I)V
    ; k_1 = 9
    bipush 9
    istore 7
L14:
    ; if k_1 != 9 goto L15
    iload 7
    bipush 9
    if_icmpne L15
    ; print k_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 7
    invokevirtual java/io/PrintStream/println(I)V
    ; k_1 = k_1 + 1
    iload 7
    iconst_1
    iadd
    istore 7
    ; goto L14
    goto L14
L15:
    ; tiep_1 = true
    iconst_1
    istore 5
    ; m_1 = 10
    bipush 10
    istore 6
L16:
    ; ifFalse tiep_1 goto L17
    iload 5
    ifeq L17
    ; print m_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 6
    invokevirtual java/io/PrintStream/println(I)V
    ; m_1 = m_1 + 1
    iload 6
    iconst_1
    iadd
    istore 6
    ; tiep_1 = 12 > m_1
    bipush 12
    iload 6
    if_icmpgt CMP3_TRUE
    iconst_0
    goto CMP3_END
CMP3_TRUE:
    iconst_1
CMP3_END:
    istore 5
    ; goto L16
    goto L16
L17:
L18:
    ; print m_1
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 6
    invokevirtual java/io/PrintStream/println(I)V
    ; m_1 = m_1 + 1
    iload 6
    iconst_1
    iadd
    istore 6
    ; tiep_1 = 14 > m_1
    bipush 14
    iload 6
    if_icmpgt CMP4_TRUE
    iconst_0
    goto CMP4_END
CMP4_TRUE:
    iconst_1
CMP4_END:
    istore 5
    ; if tiep_1 goto L18
    iload 5
    ifne L18
    return
.end method
