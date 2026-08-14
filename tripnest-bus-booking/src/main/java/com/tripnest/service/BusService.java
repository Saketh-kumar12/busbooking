package com.tripnest.service;

import com.tripnest.entity.Bus;
import com.tripnest.entity.Seat;
import com.tripnest.enums.*;
import com.tripnest.exception.ResourceNotFoundException;
import com.tripnest.repository.BusRepository;
import com.tripnest.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BusService {
    private final BusRepository busRepository; private final SeatRepository seatRepository;
    public BusService(BusRepository busRepository, SeatRepository seatRepository){this.busRepository=busRepository;this.seatRepository=seatRepository;}
    @Transactional public Bus createBus(Bus bus){
        if(busRepository.existsByBusNumberIgnoreCase(bus.getBusNumber())) throw new IllegalArgumentException("Bus number already exists.");
        if(bus.getTotalSeats()==null||bus.getTotalSeats()<4||bus.getTotalSeats()>100) throw new IllegalArgumentException("Total seats must be between 4 and 100.");
        bus.setStatus(BusStatus.ACTIVE); Bus saved=busRepository.save(bus); generateSeats(saved); return saved;
    }
    @Transactional(readOnly=true) public Bus getById(Long id){return busRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Bus not found."));}
    @Transactional public Bus updateBus(Long id, Bus updated){Bus bus=getById(id); bus.setBusName(updated.getBusName()); bus.setBusType(updated.getBusType()); bus.setOperatorName(updated.getOperatorName()); bus.setAmenities(updated.getAmenities()); return busRepository.save(bus);}
    @Transactional public Bus changeStatus(Long id, BusStatus status){Bus b=getById(id);b.setStatus(status);return busRepository.save(b);}
    @Transactional public void generateSeats(Long busId){generateSeats(getById(busId));}
    @Transactional public void generateSeats(Bus bus){
        if(seatRepository.countByBusIdAndActiveTrue(bus.getId())>0) return;
        int total=bus.getTotalSeats();
        for(int i=1;i<=total;i++){int row=(i-1)/4+1,col=(i-1)%4+1; Seat s=new Seat(); s.setBus(bus); s.setSeatNumber("S"+i); s.setRowNumber(row); s.setColumnNumber(col); s.setSeatType(isSleeper(bus.getBusType())?SeatType.SLEEPER:SeatType.SEATER); s.setPosition(col==1||col==4?SeatPosition.WINDOW:SeatPosition.AISLE); s.setActive(true); seatRepository.save(s);}
    }
    private boolean isSleeper(BusType t){return t==BusType.AC_SLEEPER||t==BusType.NON_AC_SLEEPER||t==BusType.AC_SEATER_SLEEPER;}
    public boolean isActive(Bus bus){return bus.getStatus()==BusStatus.ACTIVE;}
}
