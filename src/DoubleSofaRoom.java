public class DoubleSofaRoom extends Room {

    public DoubleSofaRoom(int number) {
        super(number, "двухместный с диваном", 5200);
    }

    public String getInfo() {
        return super.getInfo() + ". Есть дополнительное место на диване.";
    }
}
