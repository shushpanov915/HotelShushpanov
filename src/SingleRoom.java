public class SingleRoom extends Room {

    public SingleRoom(int number) {
        super(number, "одноместный", 3000);
    }

    public String getInfo() {
        return super.getInfo() + ". Подходит для одного гостя.";
    }
}
