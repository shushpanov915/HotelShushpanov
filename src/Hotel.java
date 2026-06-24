import java.util.ArrayList;

public class Hotel {

    private ArrayList<Room> rooms;
    private ArrayList<Booking> bookings;

    private int currentDay;
    private int currentHour;
    private int maxDays;
    private int stepHours;

    private int completedRequests;
    private int failedRequests;
    private int checkInRequests;
    private int bookingRequests;
    private int profit;

    public Hotel() {
        rooms = new ArrayList<>();
        bookings = new ArrayList<>();
        currentDay = 1;
        currentHour = 0;
        maxDays = 30;
        stepHours = 4;
        completedRequests = 0;
        failedRequests = 0;
        checkInRequests = 0;
        bookingRequests = 0;
        profit = 0;
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public ArrayList<Room> getRooms() {
        return rooms;
    }

    public ArrayList<Booking> getBookings() {
        return bookings;
    }

    public int getCurrentDay() {
        return currentDay;
    }

    public int getCurrentHour() {
        return currentHour;
    }

    public int getMaxDays() {
        return maxDays;
    }

    public int getStepHours() {
        return stepHours;
    }

    public int getCompletedRequests() {
        return completedRequests;
    }

    public int getFailedRequests() {
        return failedRequests;
    }

    public int getCheckInRequests() {
        return checkInRequests;
    }

    public int getBookingRequests() {
        return bookingRequests;
    }

    public int getProfit() {
        return profit;
    }

    public boolean isFinished() {
        if (currentDay > maxDays) {
            return true;
        }
        return false;
    }

    public int getCurrentAbsHour() {
        return (currentDay - 1) * 24 + currentHour;
    }

    public int getAbsHour(int day, int hour) {
        return (day - 1) * 24 + hour;
    }

    public int getDayByAbsHour(int absHour) {
        return absHour / 24 + 1;
    }

    public int getHourByAbsHour(int absHour) {
        return absHour % 24;
    }

    public Room findRoomByNumber(int number) {
        for (Room room : rooms) {
            if (room.getNumber() == number) {
                return room;
            }
        }

        return null;
    }

    public int getTypeLevel(String type) {
        if (type.equals("одноместный")) {
            return 1;
        }

        if (type.equals("двухместный")) {
            return 2;
        }

        if (type.equals("двухместный с диваном")) {
            return 3;
        }

        if (type.equals("полулюкс")) {
            return 4;
        }

        if (type.equals("люкс")) {
            return 5;
        }

        return 0;
    }

    public boolean periodsCross(int start1, int end1, int start2, int end2) {
        if (start1 < end2 && end1 > start2) {
            return true;
        }

        return false;
    }

    public boolean roomIsFreeForPeriod(Room room, int startAbsHour, int stayDays) {
        int endAbsHour = startAbsHour + stayDays * 24;

        if (room.isBusy()) {
            int busyEnd = getAbsHour(room.getCheckOutDay(), room.getCheckOutHour());
            int busyStart = getCurrentAbsHour();

            if (periodsCross(startAbsHour, endAbsHour, busyStart, busyEnd)) {
                return false;
            }
        }

        for (Booking booking : bookings) {
            if (booking.getRoomNumber() == room.getNumber()) {
                if (periodsCross(startAbsHour, endAbsHour, booking.getStartAbsHour(), booking.getEndAbsHour())) {
                    return false;
                }
            }
        }
        return true;
    }

    public Room findFreeRoomForPeriod(String type, int startAbsHour, int stayDays) {
        for (Room room : rooms) {
            if (room.getType().equals(type) && roomIsFreeForPeriod(room, startAbsHour, stayDays)) {
                return room;
            }
        }
        return null;
    }

    public Room findBetterRoomForPeriod(String type, int startAbsHour, int stayDays) {
        int level = getTypeLevel(type);

        for (Room room : rooms) {
            if (getTypeLevel(room.getType()) > level && roomIsFreeForPeriod(room, startAbsHour, stayDays)) {
                return room;
            }
        }
        return null;
    }

    public String processRequest(HotelRequest request) {
        if (isFinished()) {
            return "Период моделирования завершен.";
        }

        if (request.isBooking()) {
            return processBooking(request);
        } else {
            return processCheckIn(request);
        }
    }

    public String processBooking(HotelRequest request) {
        int startAbsHour = getCurrentAbsHour() + request.getDaysBeforeArrival() * 24;
        int startDay = getDayByAbsHour(startAbsHour);
        int startHour = getHourByAbsHour(startAbsHour);

        Room room = findFreeRoomForPeriod(request.getRoomType(), startAbsHour, request.getStayDays());
        boolean better = false;

        if (room == null) {
            room = findBetterRoomForPeriod(request.getRoomType(), startAbsHour, request.getStayDays());
            better = true;
        }

        if (room != null) {
            int price = room.getPrice();

            if (better) {
                price = price * 70 / 100;
            }

            Booking booking = new Booking(request.getGuestName(), request.getRoomType(), room.getNumber(),
                    room.getType(), startDay, startHour, request.getStayDays(), price);
            bookings.add(booking);

            completedRequests++;
            bookingRequests++;

            String text = "Бронь оформлена. Номер " + room.getNumber() + " зарезервирован: день " + startDay + ", " + startHour + ":00.";

            if (better) {
                text += " Нужного типа не было, выбран номер выше классом со скидочной ценой.";
            }
            return text;
        }

        failedRequests++;
        return "Бронь отклонена. На выбранные даты нет подходящих номеров.";
    }

    public String processCheckIn(HotelRequest request) {
        int startAbsHour = getCurrentAbsHour();

        Room room = findFreeRoomForPeriod(request.getRoomType(), startAbsHour, request.getStayDays());
        boolean better = false;

        if (room == null) {
            room = findBetterRoomForPeriod(request.getRoomType(), startAbsHour, request.getStayDays());
            better = true;
        }

        if (room != null) {
            int price = room.getPrice();

            if (better) {
                price = price * 70 / 100;
            }

            room.checkIn(request.getGuestName(), currentDay, currentHour, request.getStayDays());
            profit += price * request.getStayDays();
            completedRequests++;
            checkInRequests++;

            String text = "Клиент " + request.getGuestName() + " заселен в номер " + room.getNumber() + " на " + request.getStayDays() + " дн. Счет: " + (price * request.getStayDays()) + " руб.";

            if (better) {
                text += " Нужного типа не было, выдан номер выше классом.";
            }
            return text;
        }

        failedRequests++;
        return "Заселение отклонено. Свободных подходящих номеров нет.";
    }

    public String addHours(int hours) {
        if (isFinished()) {
            return "Период моделирования уже завершен.";
        }

        int abs = getCurrentAbsHour() + hours;
        currentDay = getDayByAbsHour(abs);
        currentHour = getHourByAbsHour(abs);

        String text = "Время моделирования: день " + currentDay + ", " + currentHour + ":00.\n";
        text += checkHotelEvents();

        if (currentDay > maxDays) {
            text += "Период моделирования завершен. Всего смоделировано 30 дней.\n";
        }
        return text;
    }

    public String nextStep() {
        return addHours(stepHours);
    }

    public String checkHotelEvents() {
        String text = "";

        for (Room room : rooms) {
            String result = room.checkOutIfTime(currentDay, currentHour);
            if (!result.equals("")) {
                text += result + "\n";
            }
        }

        for (int i = 0; i < bookings.size(); i++) {
            Booking booking = bookings.get(i);

            if (booking.isTimeToCheckIn(currentDay, currentHour)) {
                Room room = findRoomByNumber(booking.getRoomNumber());

                if (room != null && !room.isBusy()) {
                    room.checkIn(booking.getGuestName(), currentDay, currentHour, booking.getStayDays());
                    profit += booking.getPricePerDay() * booking.getStayDays();
                    checkInRequests++;

                    text += "Заезд по брони: " + booking.getGuestName() + ", номер " + room.getNumber() + ", счет: " + (booking.getPricePerDay() * booking.getStayDays()) + " руб.\n";
                } else {
                    failedRequests++;
                    text += "Ошибка брони: номер для гостя " + booking.getGuestName() + " оказался занят.\n";
                }

                bookings.remove(i);
                i--;
            }
        }

        if (text.equals("")) {
            text = "Заездов и выездов в этот момент нет.\n";
        }
        return text;
    }

    public int getBusyRoomsCount() {
        int count = 0;

        for (Room room : rooms) {
            if (room.isBusy()) {
                count++;
            }
        }
        return count;
    }

    public int getFreeRoomsCount() {
        return rooms.size() - getBusyRoomsCount();
    }

    public int getTotalRoomsByType(String type) {
        int count = 0;

        for (Room room : rooms) {
            if (room.getType().equals(type)) {
                count++;
            }
        }
        return count;
    }

    public int getBusyRoomsByType(String type) {
        int count = 0;

        for (Room room : rooms) {
            if (room.getType().equals(type) && room.isBusy()) {
                count++;
            }
        }
        return count;
    }

    public String getTypeStatistics(String type) {
        int total = getTotalRoomsByType(type);
        int busy = getBusyRoomsByType(type);
        int percent = 0;

        if (total > 0) {
            percent = busy * 100 / total;
        }

        return type + ": занято " + busy + " из " + total + ", загрузка " + percent + "%";
    }
}
