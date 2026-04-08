package org.example;
public interface Bookable {
    void bookTour(int tourId, int seats);
    void cancelBooking(int tourId);
}