/*	Lexer cho UPL: mỗi token mang vị trí (dòng, cột) để báo lỗi chính xác.
	Lỗi từ vựng được ghi vào Diagnostics rồi đọc tiếp, không dừng ở lỗi đầu tiên.
*/
package upl;

import java_cup.runtime.ComplexSymbolFactory;
import java_cup.runtime.ComplexSymbolFactory.Location;
import java_cup.runtime.Symbol;

%%

%public
%class Lexer
%cup
%unicode
%line
%column
%char

%{
  private ComplexSymbolFactory symbolFactory;
  private Diagnostics diag;
  private Location commentStart;

  public Lexer(java.io.Reader in, ComplexSymbolFactory symbolFactory, Diagnostics diag) {
    this(in);
    this.symbolFactory = symbolFactory;
    this.diag = diag;
  }

  private Location startLoc() {
    return new Location(yyline + 1, yycolumn + 1, (int) yychar);
  }

  private Location endLoc() {
    return new Location(yyline + 1, yycolumn + yylength(), (int) yychar + yylength());
  }

  private Symbol token(int type) {
    return token(type, yytext());
  }

  private Symbol token(int type, Object value) {
    return symbolFactory.newSymbol(sym.terminalNames[type], type, startLoc(), endLoc(), value);
  }

  private void error(String message) {
    diag.lexical(startLoc(), message);
  }

  private Symbol integer() {
    try {
      return token(sym.INT_LIT, Integer.valueOf(yytext()));
    } catch (NumberFormatException e) {
      error("Integer literal '" + yytext() + "' exceeds the range of type int (maximum 2147483647)");
      return token(sym.INT_LIT, 0);
    }
  }
%}

%eofval{
  if (yystate() == COMMENT) {
    diag.lexical(commentStart, "Unterminated multi-line comment (missing '*/')");
    yybegin(YYINITIAL);  // parser có thể đọc EOF nhiều lần, chỉ báo lỗi một lần
  }
  Location eof = new Location(yyline + 1, yycolumn + 1, (int) yychar);
  return symbolFactory.newSymbol("EOF", sym.EOF, eof, eof);
%eofval}

Letter     = [a-zA-Z]
Digit      = [0-9]
WhiteSpace = [ \t\f\r\n\uFEFF]+

// id hợp lệ: chữ cái trước, chữ số (nếu có) ở cuối
Identifier      = {Letter}+ {Digit}*
// id sai: chữ số ở giữa (a1b), khớp dài hơn Identifier nên được chọn
BadIdentifier   = {Letter} ({Letter} | {Digit})*
// id sai: bắt đầu bằng chữ số (2x)
DigitIdentifier = {Digit}+ {Letter} ({Letter} | {Digit})*
// id sai: có '_' hoặc chữ có dấu (so_luong, tổng)
OtherIdentifier = ([:letter:] | _) ([:letter:] | {Digit} | _)*
IntLiteral      = {Digit}+

%xstate COMMENT

%%

<YYINITIAL> {
  // từ khóa: đặt trước Identifier để thắng khi khớp cùng độ dài
  "begin"           { return token(sym.BEGIN); }
  "end"             { return token(sym.END); }
  "int"             { return token(sym.INT); }
  "bool"            { return token(sym.BOOL); }
  "if"              { return token(sym.IF); }
  "then"            { return token(sym.THEN); }
  "else"            { return token(sym.ELSE); }
  "do"              { return token(sym.DO); }
  "while"           { return token(sym.WHILE); }
  "for"             { return token(sym.FOR); }
  "print"           { return token(sym.PRINT); }
  "true"            { return token(sym.TRUE, Boolean.TRUE); }
  "false"           { return token(sym.FALSE, Boolean.FALSE); }

  // toán tử
  "+"               { return token(sym.PLUS); }
  "*"               { return token(sym.TIMES); }
  ">="              { return token(sym.GE); }
  ">"               { return token(sym.GT); }
  "=="              { return token(sym.EQ); }
  "="               { return token(sym.ASSIGN); }

  // dấu phân cách
  "("               { return token(sym.LPAREN); }
  ")"               { return token(sym.RPAREN); }
  "{"               { return token(sym.LBRACE); }
  "}"               { return token(sym.RBRACE); }
  ";"               { return token(sym.SEMI); }

  // định danh và hằng số; id sai vẫn trả về ID để parser không báo lỗi dây chuyền
  {Identifier}      { return token(sym.ID); }
  {BadIdentifier}   { error("Invalid identifier '" + yytext() + "': digits may only appear at the end of an identifier");
                      return token(sym.ID); }
  {DigitIdentifier} { error("Invalid identifier '" + yytext() + "': an identifier must start with a letter");
                      return token(sym.ID); }
  {OtherIdentifier} { error("Invalid identifier '" + yytext() + "': only letters a-z, A-Z and digits are allowed");
                      return token(sym.ID); }
  {IntLiteral}      { return integer(); }

  // bỏ qua comment một dòng và khoảng trắng; comment nhiều dòng chuyển sang COMMENT
  "//" [^\r\n]*     { }
  "/*"              { commentStart = startLoc(); yybegin(COMMENT); }

  {WhiteSpace}      { }

  // toán tử thường gặp nhưng UPL không có: báo lỗi rồi bỏ qua
  "<=" | "<" | "!=" | "-" | "/" | "%" | "&&" | "||" | "!"
                    { error("Operator '" + yytext() + "' is not part of UPL (only +, *, >, >=, == are supported)"); }
}

// bên trong comment nhiều dòng: bỏ qua mọi ký tự cho tới dấu đóng comment
<COMMENT> {
  "*/"              { yybegin(YYINITIAL); }
  [^*]+             { }
  "*"               { }
}

// mọi ký tự còn lại là ký tự lạ
[^]                 { error("Invalid character '" + yytext() + "'"); }
