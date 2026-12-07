package upl.sema;

import upl.ast.Ast.Pos;
import upl.ast.Ast.Type;

/*	Một biến: tên, kiểu, phạm vi, vị trí khai báo; id là tên nội bộ duy nhất (x_1, x_2, ...).
	UPL không cho dùng '_' trong định danh nên id không trùng tên do người dùng đặt.
*/
public record Symbol(String name, Type type, String id, Scope scope, Pos pos) {

    @Override
    public String toString() {
        return id;
    }
}
