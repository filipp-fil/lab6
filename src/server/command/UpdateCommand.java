package server.command;

import common.command.Request;
import common.response.Response;
import common.model.*;
import server.collection.CollectionManager;

import java.time.LocalDate;

public class UpdateCommand implements Command {
    private final CollectionManager collectionManager;

    public UpdateCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        long id = request.getId();

        java.util.Optional<Product> oldProductOpt = collectionManager.findById(id);

        if (oldProductOpt.isEmpty()) {
            return Response.error("Продукт с ID " + id + " не найден");
        }

        Product oldProduct = oldProductOpt.get();
        Product newProductData;

        if (request.getProductString() != null && !request.getProductString().isEmpty()) {
            newProductData = parseProductFromString(request.getProductString());
            if (newProductData == null) {
                return Response.error("Ошибка парсинга данных продукта");
            }
        }
        else if (request.getProduct() != null) {
            newProductData = request.getProduct();
        }
        else {
            return Response.error("Не указаны новые данные для продукта");
        }

        // Обновляем поля существующего продукта
        oldProduct.setName(newProductData.getName());
        oldProduct.setCoordinates(newProductData.getCoordinates());
        oldProduct.setPrice(newProductData.getPrice());
        oldProduct.setManufactureCost(newProductData.getManufactureCost());
        oldProduct.setUnitOfMeasure(newProductData.getUnitOfMeasure());

        Organization newOrg = newProductData.getManufacturer();
        Organization oldOrg = oldProduct.getManufacturer();

        if (newOrg != null && oldOrg != null) {
            oldOrg.setName(newOrg.getName());
            oldOrg.setAnnualTurnover(newOrg.getAnnualTurnover());
            oldOrg.setType(newOrg.getType());

            // Обновляем адрес
            Address newAddress = newOrg.getPostalAddress();
            Address oldAddress = oldOrg.getPostalAddress();
            if (newAddress != null && oldAddress != null) {
                oldAddress.setStreet(newAddress.getStreet());

                // Обновляем локацию
                Location newLocation = newAddress.getTown();
                Location oldLocation = oldAddress.getTown();
                if (newLocation != null && oldLocation != null) {
                    oldLocation.setX(newLocation.getX());
                    oldLocation.setY(newLocation.getY());
                    oldLocation.setZ(newLocation.getZ());
                    oldLocation.setName(newLocation.getName());
                }
            }
        }

        return Response.success("Продукт с ID " + id + " обновлён");
    }

    private Product parseProductFromString(String input) {
        try {
            String content = input.trim();
            if (content.startsWith("{") && content.endsWith("}")) {
                content = content.substring(1, content.length() - 1);
            }

            String name = null;
            Integer price = null;
            Float cost = null;
            UnitOfMeasure uom = null;
            String manufacturerName = null;
            Float manufacturerTurnover = null;
            OrganizationType manufacturerType = null;
            String street = null;
            Long locationX = null;
            Double locationY = null;
            Double locationZ = null;
            String locationName = null;

            String[] pairs = content.split(",(?=(?:[^']*'[^']*')*[^']*$)");
            for (String pair : pairs) {
                String[] kv = pair.split("=", 2);
                if (kv.length < 2) continue;
                String key = kv[0].trim().toLowerCase();
                String value = kv[1].trim();

                if (value.startsWith("'") && value.endsWith("'")) {
                    value = value.substring(1, value.length() - 1);
                }

                switch (key) {
                    case "name": name = value; break;
                    case "price": price = Integer.parseInt(value); break;
                    case "cost": cost = Float.parseFloat(value); break;
                    case "uom":
                        if (!value.isEmpty() && !"null".equals(value)) {
                            uom = UnitOfMeasure.valueOf(value.toUpperCase());
                        }
                        break;
                    case "manufacturer": manufacturerName = value; break;
                    case "manufacturer_turnover": manufacturerTurnover = Float.parseFloat(value); break;
                    case "manufacturer_type": manufacturerType = OrganizationType.valueOf(value.toUpperCase()); break;
                    case "street": street = value; break;
                    case "location_x": locationX = Long.parseLong(value); break;
                    case "location_y": locationY = Double.parseDouble(value); break;
                    case "location_z": locationZ = Double.parseDouble(value); break;
                    case "location_name": locationName = value; break;
                }
            }

            if (name == null || price == null || cost == null || manufacturerName == null) {
                return null;
            }

            Coordinates coordinates = new Coordinates(0.0f, 0.0);

            if (manufacturerTurnover == null) manufacturerTurnover = 1.0f;
            if (manufacturerType == null) manufacturerType = OrganizationType.COMMERCIAL;
            if (street == null) street = "Default Street";
            if (locationX == null) locationX = 0L;
            if (locationY == null) locationY = 0.0;
            if (locationZ == null) locationZ = 0.0;
            if (locationName == null) locationName = "Default City";

            Location location = new Location(locationX, locationY, locationZ, locationName);
            Address address = new Address(street, location);
            Organization manufacturer = new Organization(0, manufacturerName, manufacturerTurnover, manufacturerType, address);

            return new Product(0, name, coordinates, LocalDate.now(), price, cost, uom, manufacturer);

        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String getDescription() { return "обновить продукт по ID (интерактивно или строкой)"; }

    @Override
    public String getName() { return "update"; }
}