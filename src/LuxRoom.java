public class LuxRoom extends Room {

    public LuxRoom(int number) {
        super(number, "люкс", 9000);
    }

    public String getInfo() {
        return super.getInfo() + ". Самая высокая категория номера.";
    }
}
