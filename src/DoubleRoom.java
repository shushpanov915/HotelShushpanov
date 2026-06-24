public class DoubleRoom extends Room {

    public DoubleRoom(int number) {
        super(number, "двухместный", 4500);
    }

    public String getInfo() {
        return super.getInfo() + ". Подходит для двух гостей.";
    }
}
