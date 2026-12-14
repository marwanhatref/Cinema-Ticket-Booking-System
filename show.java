package com.cinema.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Show {
    private final String showId;
    private String movieId;
    private String hallId;
    private LocalDate showDate;
    private LocalTime startTime;
    private int durationMinutes;
    private double ticketPrice;

    public Show(String showId, String movieId, String hallId,
                LocalDate showDate, LocalTime startTime,
                int durationMinutes, double ticketPrice) {
        if (showId == null || showId.equals("")) {
            throw new IllegalArgumentException("Invalid show ID");
        }
        if (movieId == null || movieId.equals("")) {
            throw new IllegalArgumentException("Invalid movie ID");
        }
        if (hallId == null || hallId.equals("")) {
            throw new IllegalArgumentException("Invalid hall ID");
        }
        if (showDate == null) {
            throw new IllegalArgumentException("Invalid show date");
        }
        if (startTime == null) {
            throw new IllegalArgumentException("Invalid start time");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be greater than 0");
        }
        if (ticketPrice <= 0) {
            throw new IllegalArgumentException("Ticket price must be greater than 0");
        }

        this.showId = showId;
        this.movieId = movieId;
        this.hallId = hallId;
        this.showDate = showDate;
        this.startTime = startTime;
        this.durationMinutes = durationMinutes;
        this.ticketPrice = ticketPrice;
    }

    public String getShowId() {
        return showId;
    }

    public String getMovieId() {
        return movieId;
    }

    public String getHallId() {
        return hallId;
    }

    public LocalDate getShowDate() {
        return showDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public LocalTime getEndTime() {
        return startTime.plusMinutes(durationMinutes);
    }

    public boolean overlapsWith(Show other) {
        if (!this.hallId.equals(other.hallId)) {
            return false;
        }

        LocalDateTime start1 = LocalDateTime.of(this.showDate, this.startTime);
        LocalDateTime end1 = start1.plusMinutes(this.durationMinutes);
        LocalDateTime start2 = LocalDateTime.of(other.showDate, other.startTime);
        LocalDateTime end2 = start2.plusMinutes(other.durationMinutes);

        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    @Override
    // Returns object as multiple line string for debugging
    // more readable for us than the toText version
    public String toString() {
        return "Show{" +
            "\nshowId: '" + showId + '\'' +
            ", \nmovieId: '" + movieId + '\'' +
            ", \nhallId: '" + hallId + '\'' +
            ", \nshowDate: " + showDate +
            ", \nstartTime: " + startTime +
            ", \nendTime: " + getEndTime() +
            ", \ndurationMinutes: " + durationMinutes +
            ", \nticketPrice: " + ticketPrice +
            "\n}";
    }

    // Returns object as single line string ready to be stored in txt file
    public String toText() {
        String s = String.join("|",
            showId,
            movieId,
            hallId,
            String.valueOf(showDate),
            String.valueOf(startTime),
            String.valueOf(durationMinutes),
            String.valueOf(ticketPrice)
        );
        return s;
    }

    public static Show fromText(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 7) {
            throw new IllegalArgumentException("Invalid show data");
        }
        return new Show(
            parts[0],
            parts[1],
            parts[2],
            LocalDate.parse(parts[3]),
            LocalTime.parse(parts[4]),
            Integer.parseInt(parts[5]),
            Double.parseDouble(parts[6])
        );
    }
}
