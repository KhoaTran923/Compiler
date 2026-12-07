package upl.tac;

import java.util.List;

import upl.sema.Symbol;

// Chương trình TAC: dãy bộ bốn cùng các biến và biến tạm (kèm kiểu) cần cấp phát khi sinh mã đích.
public record TacProgram(List<Quad> code, List<Symbol> variables, List<Addr.Temp> temps) {
}
