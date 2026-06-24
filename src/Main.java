import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Random;

public class Main extends Application {

    private static Hotel hotel = new Hotel();
    private TextArea area;
    private TilePane roomsPane;
    private Label timeLabel;
    private Label freeLabel;
    private Label busyLabel;
    private Label profitLabel;
    private Label requestLabel;
    private ComboBox<String> sortBox;
    private Random random = new Random();

    public static void main(String[] args) {
        initData();
        launch(args);
    }

    public static void initData() {
        hotel.addRoom(new SingleRoom(101));
        hotel.addRoom(new SingleRoom(102));
        hotel.addRoom(new SingleRoom(103));
        hotel.addRoom(new SingleRoom(104));
        hotel.addRoom(new SingleRoom(105));

        hotel.addRoom(new DoubleRoom(201));
        hotel.addRoom(new DoubleRoom(202));
        hotel.addRoom(new DoubleRoom(203));
        hotel.addRoom(new DoubleRoom(204));
        hotel.addRoom(new DoubleRoom(205));

        hotel.addRoom(new DoubleSofaRoom(301));
        hotel.addRoom(new DoubleSofaRoom(302));
        hotel.addRoom(new DoubleSofaRoom(303));
        hotel.addRoom(new DoubleSofaRoom(304));

        hotel.addRoom(new HalfLuxRoom(401));
        hotel.addRoom(new HalfLuxRoom(402));
        hotel.addRoom(new HalfLuxRoom(403));

        hotel.addRoom(new LuxRoom(501));
        hotel.addRoom(new LuxRoom(502));
        hotel.addRoom(new LuxRoom(503));
    }

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f3f6fb;");

        Label title = new Label("Система бронирования номеров гостиницы");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #203354;");

        timeLabel = new Label();
        freeLabel = new Label();
        busyLabel = new Label();
        profitLabel = new Label();
        requestLabel = new Label();

        HBox cards = new HBox(12);
        cards.getChildren().addAll(makeInfoCard("Время", timeLabel), makeInfoCard("Свободно", freeLabel), makeInfoCard("Занято", busyLabel), makeInfoCard("Прибыль", profitLabel), makeInfoCard("Заявки", requestLabel));

        VBox top = new VBox(8);
        top.setPadding(new Insets(18, 18, 12, 18));
        top.getChildren().addAll(title, cards);
        root.setTop(top);

        Button stepButton = new Button("Следующий шаг 4 часа");
        Button autoStepButton = new Button("Шаг с заявками");
        Button requestButton = new Button("Одна заявка");
        Button roomsButton = new Button("Показать номера");
        Button bookingsButton = new Button("Показать брони");
        Button statButton = new Button("Статистика");
        Button sortButton = new Button("Сортировать");

        setButtonStyle(stepButton);
        setButtonStyle(autoStepButton);
        setButtonStyle(requestButton);
        setButtonStyle(roomsButton);
        setButtonStyle(bookingsButton);
        setButtonStyle(statButton);
        setButtonStyle(sortButton);

        sortBox = new ComboBox<>();
        sortBox.getItems().addAll("По цене", "По типу", "По занятости");
        sortBox.setValue("По цене");
        sortBox.setMaxWidth(180);

        Label menuTitle = new Label("Управление");
        menuTitle.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #203354;");

        Label hint = new Label("Шаг моделирования - 4 часа.\nИнтервал между заявками -\nслучайно от 1 до 5 часов.");
        hint.setStyle("-fx-text-fill: #5b6472; -fx-font-size: 12px;");

        VBox menu = new VBox(10);
        menu.setPadding(new Insets(15));
        menu.setPrefWidth(220);
        menu.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: #d9e1ee; -fx-border-radius: 12;");
        menu.getChildren().addAll(menuTitle, stepButton, autoStepButton, requestButton, roomsButton, bookingsButton, statButton, new Label("Сортировка:"), sortBox, sortButton, hint);

        VBox leftBox = new VBox(menu);
        leftBox.setPadding(new Insets(0, 10, 15, 18));
        root.setLeft(leftBox);

        roomsPane = new TilePane();
        roomsPane.setPadding(new Insets(10));
        roomsPane.setHgap(12);
        roomsPane.setVgap(12);
        roomsPane.setPrefColumns(4);

        ScrollPane scroll = new ScrollPane(roomsPane);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scroll);

        area = new TextArea();
        area.setEditable(false);
        area.setPrefHeight(190);
        area.setWrapText(true);
        area.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-control-inner-background: #ffffff;");

        VBox bottom = new VBox(6);
        bottom.setPadding(new Insets(0, 18, 15, 18));
        Label logTitle = new Label("Журнал работы системы");
        logTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #203354;");
        bottom.getChildren().addAll(logTitle, area);
        root.setBottom(bottom);

        stepButton.setOnAction(e -> nextStepOnly());
        requestButton.setOnAction(e -> randomRequest());
        autoStepButton.setOnAction(e -> simulateStepWithRequests());
        roomsButton.setOnAction(e -> showRooms());
        bookingsButton.setOnAction(e -> showBookings());
        statButton.setOnAction(e -> showStatistics());
        sortButton.setOnAction(e -> sortRooms(sortBox.getValue()));

        Scene scene = new Scene(root, 1050, 760);
        stage.setTitle("Гостиница - бронирование и заселение");
        stage.setScene(scene);
        stage.show();

        showStatistics();
        refreshAll();
    }

    public VBox makeInfoCard(String name, Label valueLabel) {
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px;");

        valueLabel.setStyle("-fx-text-fill: #1f2a44; -fx-font-size: 16px; -fx-font-weight: bold;");

        VBox box = new VBox(4);
        box.setPadding(new Insets(10));
        box.setMinWidth(150);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: #d9e1ee; -fx-border-radius: 12;");
        box.getChildren().addAll(nameLabel, valueLabel);
        return box;
    }

    public void setButtonStyle(Button button) {
        button.setMaxWidth(180);
        button.setStyle("-fx-background-color: #2f6fed; -fx-text-fill: white; -fx-font-weight: bold; " + "-fx-background-radius: 8; -fx-padding: 8 12 8 12;");
    }

    public HotelRequest createRandomRequest(int intervalHours) {
        String[] names = {"Иванов", "Петров", "Сидоров", "Смирнов", "Кузнецов", "Орлов", "Волков", "Соколов"};
        String[] types = {"одноместный", "двухместный", "двухместный с диваном", "полулюкс", "люкс"};

        String name = names[random.nextInt(names.length)] + " " + (random.nextInt(90) + 10);
        String type = types[random.nextInt(types.length)];
        int stayDays = random.nextInt(5) + 1;
        boolean booking = random.nextBoolean();
        int daysBeforeArrival = random.nextInt(5) + 1;

        return new HotelRequest(name, type, stayDays, booking, daysBeforeArrival, intervalHours);
    }

    public void randomRequest() {
        int interval = random.nextInt(5) + 1;
        hotel.addHours(interval);

        HotelRequest request = createRandomRequest(interval);
        String result = hotel.processRequest(request);

        area.clear();
        area.appendText("НОВАЯ ЗАЯВКА\n\n");
        area.appendText("Текущее время: день " + hotel.getCurrentDay() + ", " + hotel.getCurrentHour() + ":00\n\n");
        area.appendText(request.getInfo() + "\n\n");
        area.appendText(result);
        refreshAll();
    }

    public void simulateStepWithRequests() {
        area.clear();
        area.appendText("ШАГ МОДЕЛИРОВАНИЯ: " + hotel.getStepHours() + " ЧАСА\n\n");
        area.appendText("Интервал между заявками моделируется случайно: от 1 до 5 часов.\n\n");

        int movedHours = 0;
        int number = 1;

        while (movedHours < hotel.getStepHours() && !hotel.isFinished()) {
            int interval = random.nextInt(5) + 1;

            if (movedHours + interval > hotel.getStepHours()) {
                break;
            }

            movedHours += interval;
            area.appendText(hotel.addHours(interval));

            HotelRequest request = createRandomRequest(interval);
            String result = hotel.processRequest(request);

            area.appendText("\nЗаявка " + number + ": " + request.getInfo() + "\n");
            area.appendText(result + "\n\n");
            number++;
        }

        if (movedHours < hotel.getStepHours() && !hotel.isFinished()) {
            int rest = hotel.getStepHours() - movedHours;
            area.appendText(hotel.addHours(rest));
        }

        if (number == 1) {
            area.appendText("\nЗа этот шаг новые заявки не появились. Случайный интервал оказался больше длины шага.\n");
        }

        if (hotel.isFinished()) {
            area.appendText("\nМоделирование завершено.\n");
        }

        refreshAll();
    }

    public void nextStepOnly() {
        area.clear();
        area.appendText("ПЕРЕХОД НА СЛЕДУЮЩИЙ ШАГ\n\n");
        area.appendText(hotel.nextStep());
        refreshAll();
    }

    public void showRooms() {
        area.clear();
        area.appendText("НОМЕРА ГОСТИНИЦЫ\n\n");

        ArrayList<Room> rooms = hotel.getRooms();

        for (Room room : rooms) {
            area.appendText(room.getInfo() + "\n");
        }

        refreshAll();
    }

    public void showBookings() {
        area.clear();
        area.appendText("БРОНИ НА БЛИЖАЙШИЕ ДНИ\n\n");

        ArrayList<Booking> bookings = hotel.getBookings();

        if (bookings.size() == 0) {
            area.appendText("Броней нет");
        }

        for (Booking booking : bookings) {
            area.appendText(booking.getInfo() + "\n");
        }

        refreshAll();
    }

    public void showStatistics() {
        area.clear();
        area.appendText("СТАТИСТИКА ГОСТИНИЦЫ\n\n");

        area.appendText("Текущее время: день " + hotel.getCurrentDay() + " из " + hotel.getMaxDays() + ", " + hotel.getCurrentHour() + ":00\n");
        area.appendText("Шаг моделирования: " + hotel.getStepHours() + " часа\n");
        area.appendText("Интервал между заявками: случайно от 1 до 5 часов\n");
        area.appendText("Всего номеров: " + hotel.getRooms().size() + "\n");
        area.appendText("Свободно номеров: " + hotel.getFreeRoomsCount() + "\n");
        area.appendText("Занято номеров: " + hotel.getBusyRoomsCount() + "\n");
        area.appendText("Выполнено заявок: " + hotel.getCompletedRequests() + "\n");
        area.appendText("Отклонено заявок: " + hotel.getFailedRequests() + "\n");
        area.appendText("Оформлено броней: " + hotel.getBookingRequests() + "\n");
        area.appendText("Заселений: " + hotel.getCheckInRequests() + "\n");
        area.appendText("Прибыль гостиницы: " + hotel.getProfit() + " руб.\n");

        if (hotel.getRooms().size() > 0) {
            int percent = hotel.getBusyRoomsCount() * 100 / hotel.getRooms().size();
            area.appendText("Общая загрузка гостиницы: " + percent + "%\n");
        }

        area.appendText("\nЗагрузка по категориям:\n");
        area.appendText(hotel.getTypeStatistics("одноместный") + "\n");
        area.appendText(hotel.getTypeStatistics("двухместный") + "\n");
        area.appendText(hotel.getTypeStatistics("двухместный с диваном") + "\n");
        area.appendText(hotel.getTypeStatistics("полулюкс") + "\n");
        area.appendText(hotel.getTypeStatistics("люкс") + "\n");

        refreshAll();
    }

    public void sortRooms(String type) {
        ArrayList<Room> rooms = hotel.getRooms();

        for (int i = 0; i < rooms.size() - 1; i++) {
            for (int j = i + 1; j < rooms.size(); j++) {
                Room a = rooms.get(i);
                Room b = rooms.get(j);
                boolean needSwap = false;

                if (type.equals("По цене")) {
                    if (a.getPrice() > b.getPrice()) {
                        needSwap = true;
                    }
                }

                if (type.equals("По типу")) {
                    if (a.getType().compareTo(b.getType()) > 0) {
                        needSwap = true;
                    }
                }

                if (type.equals("По занятости")) {
                    if (a.isBusy() && !b.isBusy()) {
                        needSwap = true;
                    }
                }

                if (needSwap) {
                    rooms.set(i, b);
                    rooms.set(j, a);
                }
            }
        }

        showRooms();
    }

    public void refreshAll() {
        refreshTopInfo();
        refreshRoomsPane();
    }

    public void refreshTopInfo() {
        timeLabel.setText("день " + hotel.getCurrentDay() + ", " + hotel.getCurrentHour() + ":00");
        freeLabel.setText(hotel.getFreeRoomsCount() + " из " + hotel.getRooms().size());
        busyLabel.setText(String.valueOf(hotel.getBusyRoomsCount()));
        profitLabel.setText(hotel.getProfit() + " руб.");
        requestLabel.setText(hotel.getCompletedRequests() + " / " + hotel.getFailedRequests());
    }

    public void refreshRoomsPane() {
        roomsPane.getChildren().clear();

        ArrayList<Room> rooms = hotel.getRooms();

        for (Room room : rooms) {
            VBox card = makeRoomCard(room);
            roomsPane.getChildren().add(card);
        }
    }

    public VBox makeRoomCard(Room room) {
        Label number = new Label("№ " + room.getNumber());
        number.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #203354;");

        Label type = new Label(room.getType());
        type.setStyle("-fx-font-size: 12px; -fx-text-fill: #5b6472;");

        Label price = new Label(room.getPrice() + " руб./сутки");
        price.setStyle("-fx-font-size: 12px; -fx-text-fill: #5b6472;");

        Label status = new Label();
        status.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");

        boolean hasBooking = hasBookingForRoom(room.getNumber());
        String style;

        if (room.isBusy()) {
            status.setText("занят: " + room.getGuestName());
            style = "-fx-background-color: #ffe8e8; -fx-border-color: #ef9a9a;";
        } else if (hasBooking) {
            status.setText("есть бронь");
            style = "-fx-background-color: #fff7dc; -fx-border-color: #e4c766;";
        } else {
            status.setText("свободен");
            style = "-fx-background-color: #e9f9ef; -fx-border-color: #80c997;";
        }

        VBox box = new VBox(5);
        box.setPadding(new Insets(12));
        box.setPrefSize(180, 110);
        box.setAlignment(Pos.TOP_LEFT);
        box.setStyle(style + " -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-width: 1;");
        box.getChildren().addAll(number, type, price, status);

        if (room.isBusy()) {
            Label out = new Label("выезд: день " + room.getCheckOutDay() + ", " + room.getCheckOutHour() + ":00");
            out.setStyle("-fx-font-size: 11px; -fx-text-fill: #5b6472;");
            box.getChildren().add(out);
        }

        return box;
    }

    public boolean hasBookingForRoom(int roomNumber) {
        ArrayList<Booking> bookings = hotel.getBookings();

        for (Booking booking : bookings) {
            if (booking.getRoomNumber() == roomNumber) {
                return true;
            }
        }

        return false;
    }
}
