package com.mall.repository;

import com.mall.entity.Product;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {
    @Value("${csv.data.path}")
    private String dataPath;

    private String filePath;

    @PostConstruct
    public void init() throws IOException {
        filePath = Paths.get(dataPath, "products.csv").toString();
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            Files.createDirectories(path.getParent());
            Files.createFile(path);
            List<Product> defaultProducts = new ArrayList<>();
            defaultProducts.add(new Product(1L, "iPhone 15", 6999.0, 100, "Apple iPhone 15"));
            defaultProducts.add(new Product(2L, "MacBook Pro", 14999.0, 50, "Apple MacBook Pro"));
            defaultProducts.add(new Product(3L, "AirPods Pro", 1799.0, 200, "Apple AirPods Pro"));
            defaultProducts.add(new Product(4L, "iPad Air", 4799.0, 80, "Apple iPad Air"));
            defaultProducts.add(new Product(5L, "Apple Watch", 2999.0, 150, "Apple Watch Series 9"));
            saveAll(defaultProducts);
        }
    }

    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] line;
            boolean firstLine = true;
            while ((line = reader.readNext()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                products.add(new Product(
                    Long.parseLong(line[0]),
                    line[1],
                    Double.parseDouble(line[2]),
                    Integer.parseInt(line[3]),
                    line[4]
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return products;
    }

    public Optional<Product> findById(Long id) {
        return findAll().stream()
            .filter(p -> p.getId().equals(id))
            .findFirst();
    }

    public Product save(Product product) {
        List<Product> products = findAll();
        Optional<Product> existing = products.stream()
            .filter(p -> p.getId().equals(product.getId()))
            .findFirst();
        
        if (existing.isPresent()) {
            products.removeIf(p -> p.getId().equals(product.getId()));
        } else {
            product.setId(getNextId());
        }
        products.add(product);
        saveAll(products);
        return product;
    }

    public void deleteById(Long id) {
        List<Product> products = findAll();
        products.removeIf(p -> p.getId().equals(id));
        saveAll(products);
    }

    public void updateStock(Long productId, Integer quantity) {
        List<Product> products = findAll();
        products.stream()
            .filter(p -> p.getId().equals(productId))
            .findFirst()
            .ifPresent(p -> {
                p.setStock(p.getStock() - quantity);
                saveAll(products);
            });
    }

    private void saveAll(List<Product> products) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
            writer.writeNext(new String[]{"id", "name", "price", "stock", "description"});
            for (Product product : products) {
                writer.writeNext(new String[]{
                    product.getId().toString(),
                    product.getName(),
                    product.getPrice().toString(),
                    product.getStock().toString(),
                    product.getDescription()
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Long getNextId() {
        return findAll().stream()
            .mapToLong(Product::getId)
            .max()
            .orElse(0) + 1;
    }
}
