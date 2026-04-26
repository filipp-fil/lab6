package server.storage;

import common.model.*;
import java.io.*;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Locale;

public class FileManager {
    private final String fileName;

    public FileManager(String fileName) {
        this.fileName = fileName;
    }

    public LinkedHashSet<Product> load() {
        LinkedHashSet<Product> products = new LinkedHashSet<>();
        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println("Файл не найден: " + fileName + ". Создаётся новая коллекция.");
            return products;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                try {
                    Product product = parseProduct(line);
                    if (product != null) products.add(product);
                } catch (Exception e) {
                    System.err.println("Ошибка в строке " + lineNum + ": " + e.getMessage());
                }
            }
            System.out.println("Загружено продуктов: " + products.size());
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
        }

        return products;
    }

    public void save(LinkedHashSet<Product> products) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Product product : products) {
                writer.write(toCsvString(product));
                writer.newLine();
            }
            System.out.println("Сохранено продуктов: " + products.size());
        } catch (IOException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    private Product parseProduct(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length < 17) {
            throw new IllegalArgumentException("Недостаточно полей");
        }

        long id = Long.parseLong(parts[0].trim());
        String name = parts[1].trim();
        Float x = Float.parseFloat(parts[2].trim());
        Double y = Double.parseDouble(parts[3].trim());
        Coordinates coordinates = new Coordinates(x, y);
        LocalDate date = LocalDate.parse(parts[4].trim());
        Integer price = Integer.parseInt(parts[5].trim());
        Float cost = Float.parseFloat(parts[6].trim());
        UnitOfMeasure uom = parts[7].trim().isEmpty() ? null : UnitOfMeasure.valueOf(parts[7].trim());

        int orgId = Integer.parseInt(parts[8].trim());
        String orgName = parts[9].trim();
        Float orgTurnover = Float.parseFloat(parts[10].trim());
        OrganizationType orgType = OrganizationType.valueOf(parts[11].trim());
        String street = parts[12].trim();
        Long locX = Long.parseLong(parts[13].trim());
        Double locY = Double.parseDouble(parts[14].trim());
        Double locZ = Double.parseDouble(parts[15].trim());
        String locName = parts[16].trim();

        Location location = new Location(locX, locY, locZ, locName);
        Address address = new Address(street, location);
        Organization manufacturer = new Organization(orgId, orgName, orgTurnover, orgType, address);

        return new Product(id, name, coordinates, date, price, cost, uom, manufacturer);
    }

    private String toCsvString(Product p) {
        return String.format(Locale.US, "%d,%s,%f,%f,%s,%d,%f,%s,%d,%s,%f,%s,%s,%d,%f,%f,%s",
                p.getId(), p.getName(),
                p.getCoordinates().getX(), p.getCoordinates().getY(),
                p.getCreationDate(), p.getPrice(), p.getManufactureCost(),
                p.getUnitOfMeasure() != null ? p.getUnitOfMeasure().name() : "",
                p.getManufacturer().getId(), p.getManufacturer().getName(),
                p.getManufacturer().getAnnualTurnover(), p.getManufacturer().getType().name(),
                p.getManufacturer().getPostalAddress().getStreet(),
                p.getManufacturer().getPostalAddress().getTown().getX(),
                p.getManufacturer().getPostalAddress().getTown().getY(),
                p.getManufacturer().getPostalAddress().getTown().getZ(),
                p.getManufacturer().getPostalAddress().getTown().getName()
        );
    }
}