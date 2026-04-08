package org.example;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class TravelAgency implements Bookable, Rateable {
    // Основной список туров (ArrayList)
    private List<Tour> tours = new ArrayList<>();

    // Бронирования: ключ – индекс тура, значение – количество забронированных мест
    private Map<Integer, Integer> bookings = new HashMap<>();

    // Рейтинги: ключ – индекс тура, значение – рейтинг (0..5)
    private Map<Integer, Double> ratings = new HashMap<>();

    // Журнал изменений расписания (LinkedList)
    private LinkedList<String> scheduleLog = new LinkedList<>();

    private final String CSV_FILE = "tours.csv";
    private final String ADMIN_PASS = "1234";
    private int nextId = 0; // для идентификации тура при бронировании/рейтинге (индекс в списке)

    // Логирование изменений расписания
    private void logScheduleChange(String action, String tourName) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String entry = timestamp + " – " + action + ": " + tourName;
        scheduleLog.addFirst(entry); // свежие записи в начало
        if (scheduleLog.size() > 20) scheduleLog.removeLast(); // ограничим размер
    }

    // Добавление туров
    public void addExcursion(String name, String route, double price, int duration) {
        tours.add(new Excursion(name, route, price, duration));
        logScheduleChange("ADDED", name);
    }

    public void addCruise(String name, String route, double price, int duration) {
        tours.add(new Cruise(name, route, price, duration));
        logScheduleChange("ADDED", name);
    }

    public void addExpedition(String name, String route, double price, int duration) {
        tours.add(new Expedition(name, route, price, duration));
        logScheduleChange("ADDED", name);
    }

    // Просмотр всех
    public void viewAllTours() {
        if (tours.isEmpty()) {
            System.out.println("No tours.");
            return;
        }
        for (int i = 0; i < tours.size(); i++) {
            System.out.println(i + ". " + tours.get(i));
        }
    }

    // Удаление (админ)
    public void deleteTour(int index, String password) {
        if (!password.equals(ADMIN_PASS)) {
            System.out.println("Wrong password!");
            return;
        }
        if (index >= 0 && index < tours.size()) {
            String name = tours.get(index).getName();
            tours.remove(index);
            bookings.remove(index);
            ratings.remove(index);
            logScheduleChange("DELETED", name);
            System.out.println("Deleted.");
        } else {
            System.out.println("Invalid index.");
        }
    }

    // Редактирование маршрута/цены (админ)
    public void editTour(int index, String route, double price, String password) {
        if (!password.equals(ADMIN_PASS)) {
            System.out.println("Wrong password!");
            return;
        }
        if (index >= 0 && index < tours.size()) {
            Tour t = tours.get(index);
            if (route != null && !route.isEmpty()) t.setRoute(route);
            if (price > 0) t.setPrice(price);
            logScheduleChange("EDITED", t.getName());
            System.out.println("Tour updated.");
        } else {
            System.out.println("Invalid index.");
        }
    }

    // Поиск по названию
    public void searchByName(String keyword) {
        List<Tour> result = tours.stream()
                .filter(t -> t.getName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
        if (result.isEmpty()) System.out.println("Not found.");
        else result.forEach(System.out::println);
    }

    // Поиск по маршруту
    public void searchByRoute(String keyword) {
        List<Tour> result = tours.stream()
                .filter(t -> t.getRoute().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
        if (result.isEmpty()) System.out.println("Not found.");
        else result.forEach(System.out::println);
    }

    // Фильтр по типу
    public void filterByType(String type) {
        tours.stream()
                .filter(t -> t.getType().equalsIgnoreCase(type))
                .forEach(System.out::println);
    }

    // Фильтр по цене (до)
    public void filterByPrice(double maxPrice) {
        tours.stream()
                .filter(t -> t.getPrice() <= maxPrice)
                .forEach(System.out::println);
    }

    // Фильтр по длительности (до)
    public void filterByDuration(int maxDays) {
        tours.stream()
                .filter(t -> t.getDuration() <= maxDays)
                .forEach(System.out::println);
    }

    // Комбинированный фильтр (тип + цена + длительность)
    public void combinedFilter(String type, double maxPrice, int maxDays) {
        tours.stream()
                .filter(t -> t.getType().equalsIgnoreCase(type))
                .filter(t -> t.getPrice() <= maxPrice)
                .filter(t -> t.getDuration() <= maxDays)
                .forEach(System.out::println);
    }

    // Сортировка по названию
    public void sortByName() {
        tours.sort(Comparator.comparing(Tour::getName));
    }

    // Сортировка по цене
    public void sortByPrice() {
        tours.sort(Comparator.comparingDouble(Tour::getPrice));
    }

    // Статистика: средняя цена (DoubleSummaryStatistics) + топ-3 длинных тура (PriorityQueue)
    public void showStatistics() {
        // Количество по типам
        long excCount = tours.stream().filter(t -> t instanceof Excursion).count();
        long cruCount = tours.stream().filter(t -> t instanceof Cruise).count();
        long expCount = tours.stream().filter(t -> t instanceof Expedition).count();
        System.out.println("Excursions: " + excCount + ", Cruises: " + cruCount + ", Expeditions: " + expCount);

        // Средняя цена через DoubleSummaryStatistics
        DoubleSummaryStatistics priceStats = tours.stream()
                .mapToDouble(Tour::getPrice)
                .summaryStatistics();
        if (tours.size() > 0) {
            System.out.printf("Average price: %.2f\n", priceStats.getAverage());
        } else {
            System.out.println("Average price: N/A");
        }

        // Топ-3 длинных тура с помощью PriorityQueue (max-heap по длительности)
        PriorityQueue<Tour> topByDuration = new PriorityQueue<>(
                (a, b) -> Integer.compare(b.getDuration(), a.getDuration())
        );
        topByDuration.addAll(tours);
        System.out.println("Top-3 longest tours:");
        for (int i = 0; i < 3 && !topByDuration.isEmpty(); i++) {
            Tour t = topByDuration.poll();
            System.out.println((i+1) + ". " + t.getName() + " (" + t.getDuration() + " days)");
        }
    }

    // Реализация интерфейса Bookable
    @Override
    public void bookTour(int tourId, int seats) {
        if (tourId < 0 || tourId >= tours.size()) {
            System.out.println("Invalid tour ID.");
            return;
        }
        int current = bookings.getOrDefault(tourId, 0);
        bookings.put(tourId, current + seats);
        System.out.println("Booked " + seats + " seats for " + tours.get(tourId).getName());
    }

    @Override
    public void cancelBooking(int tourId) {
        if (tourId < 0 || tourId >= tours.size()) {
            System.out.println("Invalid tour ID.");
            return;
        }
        bookings.remove(tourId);
        System.out.println("Booking cancelled for " + tours.get(tourId).getName());
    }

    // Реализация интерфейса Rateable
    @Override
    public void rateTour(int tourId, double rating) {
        if (tourId < 0 || tourId >= tours.size()) {
            System.out.println("Invalid tour ID.");
            return;
        }
        if (rating < 0 || rating > 5) {
            System.out.println("Rating must be 0..5.");
            return;
        }
        ratings.put(tourId, rating);
        System.out.println("Rated " + tours.get(tourId).getName() + " with " + rating);
    }

    // Просмотр бронирований
    public void viewBookings() {
        if (bookings.isEmpty()) {
            System.out.println("No bookings.");
            return;
        }
        bookings.forEach((id, seats) ->
                System.out.println("Tour: " + tours.get(id).getName() + ", seats: " + seats));
    }

    // Просмотр рейтингов
    public void viewRatings() {
        if (ratings.isEmpty()) {
            System.out.println("No ratings.");
            return;
        }
        ratings.forEach((id, rate) ->
                System.out.println("Tour: " + tours.get(id).getName() + ", rating: " + rate));
    }

    // Показать журнал изменений расписания (LinkedList)
    public void showScheduleLog() {
        if (scheduleLog.isEmpty()) {
            System.out.println("Schedule log is empty.");
            return;
        }
        System.out.println("=== Schedule change log ===");
        for (String entry : scheduleLog) {
            System.out.println(entry);
        }
    }

    // Сохранение туров в CSV (сохраняем также бронирования и рейтинги? – для простоты только туры)
    public void saveToCSV() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CSV_FILE))) {
            pw.println("Name,Route,Price,Duration,Type");
            for (Tour t : tours) {
                pw.printf("%s,%s,%.2f,%d,%s\n",
                        t.getName(), t.getRoute(), t.getPrice(), t.getDuration(), t.getType());
            }
            System.out.println("Saved to " + CSV_FILE);
        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    // Загрузка туров из CSV
    public void loadFromCSV() {
        File f = new File(CSV_FILE);
        if (!f.exists()) {
            System.out.println("No CSV file found. Starting empty.");
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(CSV_FILE))) {
            String line = br.readLine(); // header
            tours.clear();
            bookings.clear();
            ratings.clear();
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 5) continue;
                String name = parts[0];
                String route = parts[1];
                double price = Double.parseDouble(parts[2]);
                int duration = Integer.parseInt(parts[3]);
                String type = parts[4];
                Tour t = null;
                switch (type) {
                    case "Excursion": t = new Excursion(name, route, price, duration); break;
                    case "Cruise": t = new Cruise(name, route, price, duration); break;
                    case "Expedition": t = new Expedition(name, route, price, duration); break;
                }
                if (t != null) tours.add(t);
            }
            System.out.println("Loaded " + tours.size() + " tours from CSV.");
        } catch (Exception e) {
            System.out.println("Load error: " + e.getMessage());
        }
    }
}