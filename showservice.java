package com.cinema.service;

import com.cinema.exception.ShowNotFoundException;
import com.cinema.exception.ShowOverlapException;
import com.cinema.model.Show;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Scanner;

public class ShowService {
    private ArrayList<Show> shows;
    private String filePath;
    private int nextId = 1;

    public ShowService() {
        this("shows.txt");
    }

    public ShowService(String filePath) {
        this.filePath = filePath;
        this.shows = new ArrayList<>();
        loadFromFile();
    }

    public Show createShow(String movieId, String hallId, LocalDate showDate,
                           LocalTime startTime, int durationMinutes, double ticketPrice)
            throws ShowOverlapException, IOException {

        String newId = "SH" + nextId;
        Show newShow = new Show(newId, movieId, hallId, showDate, startTime, durationMinutes, ticketPrice);

        if (hasOverlap(newShow, null)) {
            throw new ShowOverlapException(
                "Overlap! Hall " + hallId + " is busy on " + showDate +
                " from " + startTime + " to " + newShow.getEndTime()
            );
        }

        shows.add(newShow);
        nextId++;
        saveToFile();
        return newShow;
    }

    public Show updateShow(String showId, String newMovieId, String newHallId,
                           LocalDate newDate, LocalTime newStartTime,
                           int newDurationMinutes, double newPrice)
            throws ShowNotFoundException, ShowOverlapException, IOException {

        Show existing = getShowById(showId);
        Show updated = new Show(showId, newMovieId, newHallId, newDate, newStartTime, newDurationMinutes, newPrice);

        if (hasOverlap(updated, showId)) {
            throw new ShowOverlapException(
                "Cannot update! Hall " + newHallId + " is busy on " + newDate +
                " from " + newStartTime + " to " + updated.getEndTime()
            );
        }

        int index = shows.indexOf(existing);
        shows.set(index, updated);

        saveToFile();
        return updated;
    }

    public void deleteShow(String showId) throws ShowNotFoundException, IOException {
        Show existing = getShowById(showId);
        shows.remove(existing);
        saveToFile();
    }

    public boolean hasOverlap(Show candidate, String excludeShowId) {
        for (int i = 0; i < shows.size(); i++) {
            Show existing = shows.get(i);

            if (excludeShowId != null && existing.getShowId().equals(excludeShowId)) {
                continue;
            }

            if (candidate.overlapsWith(existing)) {
                return true;
            }
        }
        return false;
    }

    public Show getShowById(String showId) throws ShowNotFoundException {
        for (int i = 0; i < shows.size(); i++) {
            Show show = shows.get(i);
            if (show.getShowId().equals(showId)) {
                return show;
            }
        }
        throw new ShowNotFoundException("Show not found: " + showId);
    }

    public ArrayList<Show> getAllShows() {
        return new ArrayList<>(shows);
    }

    public ArrayList<Show> getShowsByMovie(String movieId) {
        ArrayList<Show> result = new ArrayList<>();
        for (int i = 0; i < shows.size(); i++) {
            Show show = shows.get(i);
            if (show.getMovieId().equals(movieId)) {
                result.add(show);
            }
        }
        return result;
    }

    public ArrayList<Show> getShowsByDate(LocalDate showDate) {
        ArrayList<Show> result = new ArrayList<>();
        for (int i = 0; i < shows.size(); i++) {
            Show show = shows.get(i);
            if (show.getShowDate().equals(showDate)) {
                result.add(show);
            }
        }
        return result;
    }

    public void saveToFile() throws IOException {
        File file = new File(filePath);
        try (PrintWriter output = new PrintWriter(file)) {
            for (int i = 0; i < shows.size(); i++) {
                output.println(shows.get(i).toFileString());
            }
        }
    }

    private void loadFromFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }

        int maxId = 0;
        try (Scanner input = new Scanner(file)) {
            while (input.hasNextLine()) {
                String line = input.nextLine();
                if (line.equals("")) {
                    continue;
                }

                Show show = Show.fromFileString(line);
                shows.add(show);

                String id = show.getShowId();
                if (id.length() > 2 && id.substring(0, 2).equals("SH")) {
                    int num = Integer.parseInt(id.substring(2));
                    if (num > maxId) {
                        maxId = num;
                    }
                }
            }
        } catch (Exception ex) {
            System.out.println("Error loading shows: " + ex.getMessage());
        }
        nextId = maxId + 1;
    }
}
