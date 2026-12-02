package com.lab3.app;

import com.lab3.model.Ship;
import com.lab3.model.ShipFactory;
import com.lab3.model.builder.CargoShipBuilder;
import com.lab3.model.builder.ShipBuilder;
import com.lab3.model.builder.ShipDirector;
import com.lab3.model.builder.TankerBuilder;
import com.lab3.service.CryptoAndArchive;
import com.lab3.service.DataFileManager;
import com.lab3.service.DataManager;
import com.lab3.service.ShipCollection;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class AppController {
    private ShipCollection collection = new ShipCollection();
    private final String TXT_PATH = "ships.txt";
    private final String XML_PATH = "ships.xml";
    private final String JSON_PATH = "ships.json";
    private final Scanner scanner = new Scanner(System.in);

    public void run() throws Exception {
        if (!new File(TXT_PATH).exists()) {
            List<String> seed = List.of(
                    "1;Танкер;Волгонефть;5000;12;2010-05-15;1500000",
                    "2;Сухогруз;Балтика;3000;15;2015-08-20;2000000",
                    "3;Танкер;Крым;7000;14;2020-01-10;3500000",
                    "Ошибочная строка",
                    "4;Буксир;Малыш;500;8;2005-11-30;-100"
            );
            Files.write(Paths.get(TXT_PATH), seed, StandardCharsets.UTF_8);
        }

        while (true) {
            System.out.println("\n=== Лабораторная работа №5 (на базе ЛР3) ===");
            System.out.println("1. Загрузить из TXT");
            System.out.println("1.1. Сохранить в TXT");
            System.out.println("2. Вывести список");
            System.out.println("3. Добавить корабль");
            System.out.println("4. Редактировать корабль");
            System.out.println("5. Удалить корабль");
            System.out.println("6. Сортировка");
            System.out.println("7. Сохранить в XML");
            System.out.println("8. Загрузить из XML");
            System.out.println("9. Сохранить в JSON");
            System.out.println("10. Загрузить из JSON");
            System.out.println("11. Шифрование / Архивация");
            System.out.println("12. Собрать корабль через Builder (Танкер/Сухогруз)");
            System.out.println("13. Показать путь к файлу данных (Singleton)");
            System.out.println("0. Выход");
            System.out.print("Выбор: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1" -> { collection = DataManager.loadFromTxt(TXT_PATH); System.out.println("Загружено!"); }
                case "1.1" -> { DataManager.saveToTxt(collection, TXT_PATH); System.out.println("Сохранено в TXT!"); }
                case "2" -> printCollection();
                case "3" -> addShip();
                case "4" -> editShip();
                case "5" -> removeShip();
                case "6" -> sortShips();
                case "7" -> { DataManager.saveToXml(collection, XML_PATH); System.out.println("Сохранено в XML!"); }
                case "8" -> { collection = DataManager.loadFromXml(XML_PATH); System.out.println("Загружено из XML!"); }
                case "9" -> { DataManager.saveToJson(collection, JSON_PATH); System.out.println("Сохранено в JSON!"); }
                case "10" -> { collection = DataManager.loadFromJson(JSON_PATH); System.out.println("Загружено из JSON!"); }
                case "11" -> cryptoMenu();
                case "12" -> buildShipWithBuilder();
                case "13" -> System.out.println("Файл данных (Singleton): "
                        + DataFileManager.getInstance().getFilePath());
                case "0" -> { return; }
                default -> System.out.println("Неверный ввод.");
            }
        }
    }

    private void printCollection() {
        System.out.println("\n--- Список кораблей ---");
        for (Ship s : collection) System.out.println(s);
    }

    private void addShip() {
        System.out.print("ID: ");
        int id = Integer.parseInt(scanner.nextLine());

        System.out.print("Тип: ");
        String type = scanner.nextLine();

        System.out.print("Модель: ");
        String model = scanner.nextLine();

        int power = 0;
        while (true) {
            try {
                System.out.print("Мощность (целое число > 0): ");
                power = Integer.parseInt(scanner.nextLine());
                if (power <= 0) throw new IllegalArgumentException("Мощность должна быть больше нуля.");
                break;
            } catch (Exception e) {
                System.out.println("Ошибка! Введите корректное целое число.");
            }
        }

        int speed = 0;
        while (true) {
            try {
                System.out.print("Скорость (целое число > 0): ");
                speed = Integer.parseInt(scanner.nextLine());
                if (speed <= 0) throw new IllegalArgumentException("Скорость должна быть больше нуля.");
                break;
            } catch (Exception e) {
                System.out.println("Ошибка! Введите корректное целое число.");
            }
        }

        LocalDate date = null;
        while (true) {
            try {
                System.out.print("Дата (гггг-мм-дд, например 2023-05-15): ");
                date = LocalDate.parse(scanner.nextLine());
                break;
            } catch (Exception e) {
                System.out.println("Ошибка! Неверный формат даты или несуществующая дата (месяц от 1 до 12, день от 1 до 31).");
            }
        }

        double price = 0;
        while (true) {
            try {
                System.out.print("Цена (число >= 0): ");
                price = Double.parseDouble(scanner.nextLine());
                if (price < 0) throw new IllegalArgumentException("Цена не может быть отрицательной.");
                break;
            } catch (Exception e) {
                System.out.println("Ошибка! Введите корректное число.");
            }
        }

        collection.add(ShipFactory.createShip(id, type, model, power, speed, date, price));
        System.out.println("Корабль добавлен.");
    }

    private void editShip() {
        System.out.print("ID для редактирования: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine());
        } catch (Exception e) {
            System.out.println("Ошибка! ID должен быть числом.");
            return;
        }

        Ship ship = collection.getShipsMap().get(id);
        if (ship == null) {
            System.out.println("Корабль с таким ID не найден.");
            return;
        }

        System.out.print("Новый тип (" + ship.getType() + ", оставь пустым, чтобы не менять): ");
        String t = scanner.nextLine();
        if (!t.isBlank()) ship.setType(t);

        while (true) {
            try {
                System.out.print("Новая цена (" + ship.getPrice() + ", оставь пустым, чтобы не менять): ");
                String p = scanner.nextLine();
                if (p.isBlank()) break;

                double newPrice = Double.parseDouble(p);
                if (newPrice < 0) {
                    System.out.println("Ошибка! Цена не может быть отрицательной. Введите ещё раз.");
                    continue;
                }

                ship.setPrice(newPrice);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Ошибка! Введите корректное число.");
            }
        }

        collection.update(ship);
        System.out.println("Корабль успешно обновлен.");
    }

    private void removeShip() {
        System.out.print("ID для удаления: ");
        int id = Integer.parseInt(scanner.nextLine());
        collection.remove(id);
        System.out.println("Удалено.");
    }

    private void sortShips() {
        System.out.print("Поле (price/speed/model): ");
        String field = scanner.nextLine();
        collection.sortByField(field, true);
        System.out.println("Отсортировано.");
    }

    private void cryptoMenu() throws IOException {
        System.out.print("Текст для шифрования: ");
        String text = scanner.nextLine();
        String key = "SecretKey";

        String enc = CryptoAndArchive.xorEncryptDecrypt(text, key);
        System.out.println("Зашифровано: " + enc);
        System.out.println("Расшифровано: " + CryptoAndArchive.xorEncryptDecrypt(enc, key));
        System.out.println("MD5: " + CryptoAndArchive.computeMD5(text));

        DataManager.saveToJson(collection, JSON_PATH);

        CryptoAndArchive.createZipArchive(JSON_PATH, "ships.zip");
        System.out.println("Архив ships.zip создан.");

        CryptoAndArchive.createJarArchive(JSON_PATH, "ships.jar");
        System.out.println("Архив ships.jar создан.");
    }

    private void buildShipWithBuilder() {
        try {
            System.out.print("ID: ");
            int id = Integer.parseInt(scanner.nextLine());

            System.out.print("Тип (1 - Танкер, 2 - Сухогруз): ");
            String typeChoice = scanner.nextLine();

            System.out.print("Модель: ");
            String model = scanner.nextLine();

            System.out.print("Мощность: ");
            int power = Integer.parseInt(scanner.nextLine());

            System.out.print("Скорость: ");
            int speed = Integer.parseInt(scanner.nextLine());

            System.out.print("Дата (гггг-мм-дд): ");
            String date = scanner.nextLine();

            System.out.print("Цена: ");
            double price = Double.parseDouble(scanner.nextLine());

            ShipBuilder builder = typeChoice.equals("1")
                    ? new TankerBuilder()
                    : new CargoShipBuilder();

            ShipDirector director = new ShipDirector(builder);
            Ship built = director.construct(id, model, power, speed, date, price);

            collection.add(built);
            System.out.println("Корабль собран через Builder: " + built);
        } catch (Exception e) {
            System.out.println("Ошибка сборки: " + e.getMessage());
        }
    }
}