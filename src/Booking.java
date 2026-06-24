public class Booking {

    private String guestName;
    private String requestedType;
    private int roomNumber;
    private String realType;
    private int startDay;
    private int startHour;
    private int stayDays;
    private int pricePerDay;

    public Booking(String guestName, String requestedType, int roomNumber, String realType, int startDay, int startHour, int stayDays, int pricePerDay) {
        this.guestName = guestName;
        this.requestedType = requestedType;
        this.roomNumber = roomNumber;
        this.realType = realType;
        this.startDay = startDay;
        this.startHour = startHour;
        this.stayDays = stayDays;
        this.pricePerDay = pricePerDay;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRequestedType() {
        return requestedType;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getRealType() {
        return realType;
    }

    public int getStartDay() {
        return startDay;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getStayDays() {
        return stayDays;
    }

    public int getPricePerDay() {
        return pricePerDay;
    }

    public boolean isTimeToCheckIn(int day, int hour) {
        if (day > startDay) {
            return true;
        }

        if (day == startDay && hour >= startHour) {
            return true;
        }
        return false;
    }

    public int getStartAbsHour() {
        return (startDay - 1) * 24 + startHour;
    }

    public int getEndAbsHour() {
        return getStartAbsHour() + stayDays * 24;
    }

    public String getInfo() {
        return "Гость: " + guestName + ", запрошен: " + requestedType + ", номер: " + roomNumber + " (" + realType + "), заезд: день " + startDay + ", " + startHour + ":00, срок: " + stayDays + " дн., цена: " + pricePerDay + " руб./сутки";
    }
}
