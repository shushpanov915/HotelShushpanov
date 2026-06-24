public class HotelRequest {

    private String guestName;
    private String roomType;
    private int stayDays;
    private boolean booking;
    private int daysBeforeArrival;
    private int intervalHours;

    public HotelRequest(String guestName, String roomType, int stayDays, boolean booking, int daysBeforeArrival, int intervalHours) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.stayDays = stayDays;
        this.booking = booking;
        this.daysBeforeArrival = daysBeforeArrival;
        this.intervalHours = intervalHours;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getStayDays() {
        return stayDays;
    }

    public boolean isBooking() {
        return booking;
    }

    public int getDaysBeforeArrival() {
        return daysBeforeArrival;
    }

    public int getIntervalHours() {
        return intervalHours;
    }

    public String getInfo() {
        String text = "Интервал с прошлой заявкой: " + intervalHours + " ч. Гость: " + guestName + ", тип номера: " + roomType + ", срок: " + stayDays + " дн.";

        if (booking) {
            text += ", заявка на бронирование, заезд через " + daysBeforeArrival + " дн.";
        } else {
            text += ", заявка на заселение сейчас";
        }
        return text;
    }
}
