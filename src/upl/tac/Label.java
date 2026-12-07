package upl.tac;

// Nhãn đích của lệnh nhảy: L1, L2, ...
public record Label(int id) implements Operand {

    @Override
    public String toString() {
        return "L" + id;
    }
}
