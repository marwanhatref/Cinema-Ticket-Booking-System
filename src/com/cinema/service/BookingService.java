package com.cinema.service;

import com.cinema.enums.BookingStatus;
import com.cinema.model.Booking;
import com.cinema.storage.BookingFileStorage;

import java.io.IOException;
import java.util.ArrayList;

public class BookingService {
    private ArrayList<Booking> bookings;
    private BookingFileStorage storage;

    // note: check for sucessful bookings file loading on program start
    public BookingService() throws IOException{
        storage = new BookingFileStorage();
        bookings = storage.loadAll();
    }
    // returns 1 when creation and save are successful and 0 otherwise
    public boolean createBooking(String customerId, String showId, ArrayList<String> seatIds){
        int maxId = 0;
        if(!bookings.isEmpty())
            maxId = Integer.parseInt(bookings.get(bookings.size()-1).getBookingId().replace("B", ""));
        Booking booking = new Booking("B"+String.valueOf(maxId+1), customerId, showId, seatIds);
        try{
            // adds the booking to the bookings list and bookings file
            storage.save(booking);
            bookings.add(booking);
            return true;
        }catch(IOException e){
            e.printStackTrace();
            return false;
        }
    }
    // returns 1 on success and 0 otherwise
    public boolean addBookings(ArrayList<Booking> newBookings) {
        try{
            // adds a list of bookings to bookings list and bookings file
            storage.saveAll(newBookings);
            bookings.addAll(newBookings);
            return true;
        }
        catch(IOException e){
            e.printStackTrace();
            return false;
        }
    }
    // returns a copy of bookings list (Shallow copy)
    public ArrayList<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }
    // returns a Booking if found otherwise returns null
    public Booking getBookingById(String bookingId){
        for(Booking booking: bookings){
            if(booking.getBookingId().equals(bookingId))
                return booking;
        }
        return null;
    }
    // returns true if the booking is cancelled and 0 otherwise
    public boolean cancelBooking(String bookingId){
        Booking booking = getBookingById(bookingId);
        if(booking == null || booking.getStatus() == BookingStatus.CANCELLED)
            return false; // not found or already cancelled
        try{
            // cancels a booking and updates the bookings in storage
            booking.cancel();
            storage.updateAll(bookings);
            return true; // cancelled successfully
        }catch(IOException e){
            e.printStackTrace();
            return false; // couldn't update the file
        }
    }
    // returns Active Bookings for this Show (Excludes Cancelled Bookings)
    public ArrayList<Booking> getBookingsByShowId(String showId){
        ArrayList<Booking> bookingsForThisShow = new ArrayList<>();
        for(Booking booking: bookings){
            if(booking.getShowId().equals(showId) && booking.getStatus() == BookingStatus.BOOKED)
                bookingsForThisShow.add(booking);
        }
        return bookingsForThisShow;
    }
    // returns bookings for this customer
    public ArrayList<Booking> getBookingsByCustomerId(String customerId){
        ArrayList<Booking> bookingsForThisCustomer = new ArrayList<>();
        for(Booking booking: bookings){
            if(booking.getCustomerId().equals(customerId))
                bookingsForThisCustomer.add(booking);
        }
        return bookingsForThisCustomer;
    }

    // returns unavailable seats' IDs for a specific Show 
    public ArrayList<String> getUnavailableSeatIds(String ShowId){
        ArrayList<Booking> bookingsForThisShow = getBookingsByShowId(ShowId);
        ArrayList<String> unavailableSeatIds = new ArrayList<>();
        for(Booking booking: bookingsForThisShow){
            unavailableSeatIds.addAll(booking.getSeatIds());
        }
        return unavailableSeatIds;
    }
}
