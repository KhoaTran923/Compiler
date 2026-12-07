package upl.tac;

// Toán hạng của một bộ bốn: địa chỉ (biến, biến tạm, hằng) hoặc nhãn.
public sealed interface Operand permits Addr, Label {
}
