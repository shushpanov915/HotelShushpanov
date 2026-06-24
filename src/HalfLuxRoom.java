public class HalfLuxRoom extends Room {

    public HalfLuxRoom(int number) {
        super(number, "полулюкс", 6500);
    }

    public String getInfo() {
        return super.getInfo() + ". Номер повышенной комфортности.";
    }
}
