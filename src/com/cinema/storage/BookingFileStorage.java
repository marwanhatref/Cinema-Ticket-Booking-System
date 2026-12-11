package com.cinema.storage;

import com.cinema.model.Booking;
import com.cinema.enums.BookingStatus;
import java.util.ArrayList;
import java.util.Arrays;
import java.io.*;
import java.time.LocalDateTime;

public class BookingFileStorage implements FileStorable<Booking> {
    @Override
    // saves(adds) one Booking to the file
    public void save(Booking item){
        try{                                                 // true makes the writer append not overwrite
            BufferedWriter appender = new BufferedWriter(new FileWriter("data/bookings.txt", true));
            appender.write(item.toText());
            appender.newLine();
            appender.close();
        }catch(IOException e){
            e.printStackTrace();
        }
    }
    @Override
    // loads all Booking objects from the file and returns the list of all Bookings
    public ArrayList<Booking> loadAll(){
        ArrayList<Booking> bookings = new ArrayList<>();
        try{
            BufferedReader reader = new BufferedReader(new FileReader("data/bookings.txt"));
            String line;
            while ((line = reader.readLine()) != null) { // for each line till we reach the end of file
                String[] attributes = line.split("\\|"); // turn the '|' separated attributes to an array
                Booking b = new Booking(attributes[0], attributes[1], attributes[2],
                    new ArrayList<>(Arrays.asList(attributes[3].split(","))),
                    BookingStatus.valueOf(attributes[4]),
                    LocalDateTime.parse(attributes[5])
                );
                bookings.add(b); // add to the bookings List
            }
            reader.close();
        }catch(IOException e){
            e.printStackTrace();
        }
        return bookings;
    }
    @Override
    // saves(adds) a list of Bookings
    public void saveAll(ArrayList<Booking> bookings){
        try{
            BufferedWriter writer = new BufferedWriter(new FileWriter("data/bookings.txt", true));
            for(Booking booking : bookings){ 
                writer.write(booking.toText());
                writer.newLine();
            }
            writer.close();
        }catch(IOException e){
            e.printStackTrace();
        }
        return;
    }
}
