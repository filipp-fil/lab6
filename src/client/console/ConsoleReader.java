package client.console;

import common.model.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class ConsoleReader {
    private final BufferedReader reader;

    public ConsoleReader() {
        this.reader = new BufferedReader(new InputStreamReader(System.in));
    }

    public Product readProduct() {
        try {
            System.out.println("\n=== Создание нового продукта ===");

            String name = readName();
            Coordinates coords = readCoordinates();
            Integer price = readPrice();
            Float cost = readCost();
            UnitOfMeasure uom = readUnitOfMeasure();
            Organization org = readOrganization();

            return new Product(0, name, coords, java.time.LocalDate.now(), price, cost, uom, org);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка ввода", e);
        }
    }

    private String readName() throws IOException {
        while (true) {
            System.out.print("Название продукта: ");
            String name = reader.readLine().trim();
            if (!name.isEmpty()) return name;
            System.out.println("Имя не может быть пустым!");
        }
    }

    private Coordinates readCoordinates() throws IOException {
        System.out.println("Координаты:");
        float x;
        while (true) {
            System.out.print("  X: ");
            try {
                x = Float.parseFloat(reader.readLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Введите число!");
            }
        }
        double y;
        while (true) {
            System.out.print("  Y: ");
            try {
                y = Double.parseDouble(reader.readLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Введите число!");
            }
        }
        return new Coordinates(x, y);
    }

    private Integer readPrice() throws IOException {
        while (true) {
            System.out.print("Цена (>0): ");
            try {
                int price = Integer.parseInt(reader.readLine());
                if (price > 0) return price;
                System.out.println("Цена должна быть > 0!");
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число!");
            }
        }
    }

    private Float readCost() throws IOException {
        while (true) {
            System.out.print("Стоимость производства: ");
            try {
                return Float.parseFloat(reader.readLine());
            } catch (NumberFormatException e) {
                System.out.println("Введите число!");
            }
        }
    }

    private UnitOfMeasure readUnitOfMeasure() throws IOException {
        while (true) {
            System.out.print("Единица измерения (KILOGRAMS, METERS, LITERS, MILLILITERS, или пусто): ");
            String uomStr = reader.readLine().trim();
            if (uomStr.isEmpty()) return null;
            try {
                return UnitOfMeasure.valueOf(uomStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Неверная единица измерения! Доступны: KILOGRAMS, METERS, LITERS, MILLILITERS");
            }
        }
    }

    private Organization readOrganization() throws IOException {
        System.out.println("Производитель:");

        String name = readOrgName();
        Float turnover = readTurnover();
        OrganizationType type = readOrgType();
        Address address = readAddress();

        return new Organization(0, name, turnover, type, address);
    }

    private String readOrgName() throws IOException {
        while (true) {
            System.out.print("  Название организации: ");
            String name = reader.readLine().trim();
            if (!name.isEmpty()) return name;
            System.out.println("Название не может быть пустым!");
        }
    }

    private Float readTurnover() throws IOException {
        while (true) {
            System.out.print("  Годовой оборот (>0): ");
            try {
                float turnover = Float.parseFloat(reader.readLine());
                if (turnover > 0) return turnover;
                System.out.println("Оборот должен быть > 0!");
            } catch (NumberFormatException e) {
                System.out.println("Введите число!");
            }
        }
    }

    private OrganizationType readOrgType() throws IOException {
        while (true) {
            System.out.print("  Тип (COMMERCIAL, PUBLIC, GOVERNMENT, TRUST, PRIVATE_LIMITED_COMPANY): ");
            String typeStr = reader.readLine().trim().toUpperCase();
            try {
                return OrganizationType.valueOf(typeStr);
            } catch (IllegalArgumentException e) {
                System.out.println("Неверный тип! Доступны: COMMERCIAL, PUBLIC, GOVERNMENT, TRUST, PRIVATE_LIMITED_COMPANY");
            }
        }
    }

    private Address readAddress() throws IOException {
        System.out.print("  Улица: ");
        String street = reader.readLine().trim();

        System.out.println("  Местоположение:");

        long x;
        while (true) {
            System.out.print("    X: ");
            try {
                x = Long.parseLong(reader.readLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число!");
            }
        }

        double y;
        while (true) {
            System.out.print("    Y: ");
            try {
                y = Double.parseDouble(reader.readLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Введите число (например, 10.5)!");
            }
        }

        double z;
        while (true) {
            System.out.print("    Z: ");
            try {
                z = Double.parseDouble(reader.readLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Введите число (например, 20.3)!");
            }
        }

        System.out.print("    Название: ");
        String name = reader.readLine();

        Location location = new Location(x, y, z, name);
        return new Address(street, location);
    }

    public String readLine() {
        try {
            return reader.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void close() {
        try {
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}