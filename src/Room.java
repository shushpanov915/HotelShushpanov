public class Room {

    private int number;
    private String type;
    private int price;
    private boolean busy;
    private String guestName;
    private int checkOutDay;
    private int checkOutHour;

    public Room(int number, String type, int price) {
        this.number = number;
        this.type = type;
        this.price = price;
        this.busy = false;
        this.guestName = "";
        this.checkOutDay = 0;
        this.checkOutHour = 0;
    }

    public int getNumber() {
        return number;
    }

    public String getType() {
        return type;
    }

    public int getPrice() {
        return price;
    }

    public boolean isBusy() {
        return busy;
    }

    public String getGuestName() {
        return guestName;
    }

    public int getCheckOutDay() {
        return checkOutDay;
    }

    public int getCheckOutHour() {
        return checkOutHour;
    }

    public void checkIn(String guestName, int currentDay, int currentHour, int stayDays) {
        this.busy = true;
        this.guestName = guestName;
        this.checkOutDay = currentDay + stayDays;
        this.checkOutHour = currentHour;
    }

    public String checkOutIfTime(int currentDay, int currentHour) {
        if (busy) {
            if (currentDay > checkOutDay || currentDay == checkOutDay && currentHour >= checkOutHour) {
                String text = "Гость " + guestName + " выехал из номера " + number + ". Счет закрыт.";
                busy = false;
                guestName = "";
                checkOutDay = 0;
                checkOutHour = 0;
                return text;
            }
        }
        return "";
    }

    public String getInfo() {
        String text = "Номер " + number + ", " + type + ", цена " + price + " руб/сутки";

        if (busy) {
            text += ", занят: " + guestName + ", выезд: день " + checkOutDay + ", " + checkOutHour + ":00";
        } else {
            text += ", свободен";
        }
        return text;
    }
}
