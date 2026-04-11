package com.mall.repository;

import com.mall.entity.Order;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import javax.annotation.PostConstruct;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class OrderRepository {
    @Value("${csv.data.path}")
    private String dataPath;

    private String filePath;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @PostConstruct
    public void init() throws IOException {
        filePath = Paths.get(dataPath, "orders.csv").toString();
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            Files.createDirectories(path.getParent());
            Files.createFile(path);
            try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
                writer.writeNext(new String[]{"id", "userId", "productId", "productName", "quantity", "totalPrice", "orderTime"});
            }
        }
    }

    public List<Order> findAll() {
        List<Order> orders = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] line;
            boolean firstLine = true;
            while ((line = reader.readNext()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                orders.add(new Order(
                    Long.parseLong(line[0]),
                    Long.parseLong(line[1]),
                    Long.parseLong(line[2]),
                    line[3],
                    Integer.parseInt(line[4]),
                    Double.parseDouble(line[5]),
                    LocalDateTime.parse(line[6], FORMATTER)
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<Order> findByUserId(Long userId) {
        return findAll().stream()
            .filter(o -> o.getUserId().equals(userId))
            .collect(Collectors.toList());
    }

    public Order save(Order order) {
        List<Order> orders = findAll();
        order.setId(getNextId());
        if (order.getOrderTime() == null) {
            order.setOrderTime(LocalDateTime.now());
        }
        orders.add(order);
        saveAll(orders);
        return order;
    }

    private void saveAll(List<Order> orders) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
            writer.writeNext(new String[]{"id", "userId", "productId", "productName", "quantity", "totalPrice", "orderTime"});
            for (Order order : orders) {
                writer.writeNext(new String[]{
                    order.getId().toString(),
                    order.getUserId().toString(),
                    order.getProductId().toString(),
                    order.getProductName(),
                    order.getQuantity().toString(),
                    order.getTotalPrice().toString(),
                    order.getOrderTime().format(FORMATTER)
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Long getNextId() {
        return findAll().stream()
            .mapToLong(Order::getId)
            .max()
            .orElse(0) + 1;
    }
}
