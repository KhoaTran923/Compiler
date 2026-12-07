package upl.tac;

import upl.ast.Ast.Type;
import upl.sema.Symbol;

/*	Địa chỉ trong TAC: biến của chương trình, biến tạm do trình biên dịch sinh ra, hoặc hằng.
	Mỗi địa chỉ mang kiểu int/bool cần cho bước sinh mã đích; giá trị bool được biểu diễn bằng 0/1.
*/
public sealed interface Addr extends Operand permits Addr.Name, Addr.Temp, Addr.Const {

    Type type();

    // Biến của chương trình, viết bằng tên nội bộ duy nhất (x_1, x_2, ...).
    record Name(Symbol symbol) implements Addr {
        @Override
        public Type type() {
            return symbol.type();
        }

        @Override
        public String toString() {
            return symbol.id();
        }
    }

    // Biến tạm t1, t2, ...
    record Temp(int id, Type type) implements Addr {
        @Override
        public String toString() {
            return "t" + id;
        }
    }

    // Hằng int, hoặc hằng bool với value là 0/1.
    record Const(int value, Type type) implements Addr {
        @Override
        public String toString() {
            if (type == Type.BOOL) {
                return value != 0 ? "true" : "false";
            }
            return String.valueOf(value);
        }
    }
}
