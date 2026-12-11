package com.cinema.storage;
import java.util.ArrayList;

public interface FileStorable<Entity> {
    ArrayList<Entity> loadAll();
    void save(Entity item);
    void saveAll(ArrayList<Entity> items);
}
