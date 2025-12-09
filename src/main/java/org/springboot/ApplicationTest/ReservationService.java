package org.springboot.ApplicationTest;

import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ReservationService
{

    private final Map<Long, Reservation> reservationMap;
    private final AtomicLong idCounter;     //МНОГОПОТОЧНЫЙ ЛОНГ

    public ReservationService() {
        this.reservationMap = new HashMap<>();
        idCounter = new AtomicLong();
    }

    public Reservation getReservationById(Long id) {
       if(!reservationMap.containsKey(id))
       {
            throw new NoSuchElementException("Not found reservation by id: " + id);
       }
       else{
            return reservationMap.get(id);
        }
    }

    public List<Reservation> findAllReservations()
    {
        return reservationMap.values().stream().toList();
    }


    public Reservation createReservation(Reservation createToReservation) {
        if(createToReservation.id() != null){
            throw new IllegalArgumentException("Id should be empty");
        }
        if(createToReservation.status() != null) {

            throw new IllegalArgumentException("Status shoud be empty");
        }else{

            var newReservation = new Reservation(
                    idCounter.incrementAndGet(),
                    createToReservation.userId(),
                    createToReservation.roomId(),
                    createToReservation.startDate(),
                    createToReservation.endDate(),
                    ReservationStatus.PENDING
            );
            reservationMap.put(newReservation.id(), newReservation);
            return newReservation;
        }
    }

    public Reservation updateReservation(Long id, Reservation reservationToUpdate)
    {
        if(!reservationMap.containsKey(id)){
            throw new NoSuchElementException("Not found reservation by id: " + id);
        }
        var reservation = reservationMap.get(id);
        if(reservation.status() != ReservationStatus.PENDING){
            throw new IllegalStateException("Cannot modify reservation: status " + reservation.status());
        }else{
            var updateReservation = new Reservation(
                    reservation.id(),
                    reservationToUpdate.userId(),
                    reservationToUpdate.roomId(),
                    reservationToUpdate.startDate(),
                    reservationToUpdate.endDate(),
                    ReservationStatus.PENDING
            );
            reservationMap.put(reservation.id(), updateReservation);
            return updateReservation;
        }
    }

    public void deleteReservation(Long id)
    {
        if(!reservationMap.containsKey(id)){
            throw new NoSuchElementException("Not found reservation by id: " + id);
        }
        else{
            reservationMap.remove(id);
        }
    }

    public Reservation approveReservation(Long id) {
        if(!reservationMap.containsKey(id)){
            throw new NoSuchElementException("Not found reservation by id:" + id);
        }
        var reservation = reservationMap.get(id);
        if(reservation.status() != ReservationStatus.PENDING){
            throw new IllegalStateException("Cannot approve reservation: status " + reservation.status());
        }
        var isConflict = isReservationConflict(reservation);
        if(isConflict){
            throw new IllegalStateException("Cannot approve reservation because of conflict");
        }
        var approveReservation = new Reservation(
                reservation.id(),
                reservation.userId(),
                reservation.roomId(),
                reservation.startDate(),
                reservation.endDate(),
                ReservationStatus.APPROVED
        );
        reservationMap.put(reservation.id(), approveReservation);
        return approveReservation;
    }

    private boolean isReservationConflict(Reservation reservation){
        for(Reservation exestReservation : reservationMap.values()){
            if(reservation.id().equals(exestReservation.id())){
                continue;
            }
            if(!reservation.roomId().equals(exestReservation.roomId())){
                continue;
            }
            if(!exestReservation.status().equals(ReservationStatus.APPROVED)){
                continue;
            }
            if(reservation.startDate().isBefore(exestReservation.endDate()) && exestReservation.startDate().isBefore(reservation.endDate())){
                return true;
            }
        }
        return false;
    }
}
