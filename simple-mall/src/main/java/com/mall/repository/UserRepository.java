package com.mall.repository;

import com.mall.entity.User;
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
public class UserRepository {
    @Value("${csv.data.path}")
    private String dataPath;

    private String filePath;

    @PostConstruct
    public void init() throws IOException {
        filePath = Paths.get(dataPath, "users.csv").toString();
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            Files.createDirectories(path.getParent());
            Files.createFile(path);
            List<User> defaultUsers = new ArrayList<>();
            defaultUsers.add(new User(1L, "admin", "admin123", true));
            defaultUsers.add(new User(2L, "user1", "user123", false));
            defaultUsers.add(new User(3L, "user2", "user123", false));
            saveAll(defaultUsers);
        }
    }

    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] line;
            boolean firstLine = true;
            while ((line = reader.readNext()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                users.add(new User(
                    Long.parseLong(line[0]),
                    line[1],
                    line[2],
                    Boolean.parseBoolean(line[3])
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }

    public Optional<User> findByUsername(String username) {
        return findAll().stream()
            .filter(u -> u.getUsername().equals(username))
            .findFirst();
    }

    public Optional<User> findById(Long id) {
        return findAll().stream()
            .filter(u -> u.getId().equals(id))
            .findFirst();
    }

    public User save(User user) {
        List<User> users = findAll();
        Optional<User> existing = users.stream()
            .filter(u -> u.getId().equals(user.getId()))
            .findFirst();
        
        if (existing.isPresent()) {
            users.removeIf(u -> u.getId().equals(user.getId()));
        } else {
            user.setId(getNextId());
        }
        users.add(user);
        saveAll(users);
        return user;
    }

    public void deleteById(Long id) {
        List<User> users = findAll();
        users.removeIf(u -> u.getId().equals(id));
        saveAll(users);
    }

    private void saveAll(List<User> users) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
            writer.writeNext(new String[]{"id", "username", "password", "admin"});
            for (User user : users) {
                writer.writeNext(new String[]{
                    user.getId().toString(),
                    user.getUsername(),
                    user.getPassword(),
                    String.valueOf(user.isAdmin())
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Long getNextId() {
        return findAll().stream()
            .mapToLong(User::getId)
            .max()
            .orElse(0) + 1;
    }
}
