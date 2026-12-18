package com.travelassistant.service;

import com.travelassistant.dao.DestinationDao;
import com.travelassistant.dao.FlightBookingDao;
import com.travelassistant.dao.FlightDao;
import com.travelassistant.dao.PaymentDao;
import com.travelassistant.model.Flight;
import com.travelassistant.model.FlightBooking;
import com.travelassistant.model.Payment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class FlightBookingService {

	private final FlightBookingDao fbDao;
	private final FlightDao flightDao;
	private final PaymentDao paymentDao;
	private final DestinationDao destinationDao;
	
	public FlightBookingService(FlightBookingDao fbDao, FlightDao flightDao, PaymentDao paymentDao, DestinationDao destinationDao) {
		this.fbDao = fbDao;
		this.flightDao = flightDao;
		this.paymentDao = paymentDao;
		this.destinationDao=destinationDao;
	}

	@Transactional
	public FlightBooking book(Long userId, Long flightId, int passengers) {
		if (passengers < 1)
			throw new RuntimeException("At least 1 passenger required");
		Flight f = flightDao.findById(flightId).orElseThrow(() -> new RuntimeException("Flight not found"));

		BigDecimal total = f.getPrice().multiply(BigDecimal.valueOf(passengers));
		LocalDate departureDate = f.getDepartureTime() != null ? f.getDepartureTime().toLocalDate()
				: LocalDate.now().plusDays(1);

		FlightBooking fb = new FlightBooking();
		fb.setBookingId(null);
		fb.setUserId(userId);
		fb.setFlightId(flightId);
		fb.setDepartureDate(departureDate);
		fb.setPassengers(passengers);
		fb.setTotalAmount(total);
		fb.setStatus("CONFIRMED");

		Long id = fbDao.insert(fb);
		fb.setFlightBookingId(id);

		Payment p = new Payment();
		p.setBookingId(null);
		p.setFlightBookingId(id); // the standalone flight row
		p.setActivityBookingId(null);
		p.setReferenceType("FLIGHT");
		p.setAmount(total);
		p.setMethod("SIMULATED");
		p.setCardLastFourDigitsEncrypted("****1234");
		p.setStatus("PAID");
		paymentDao.insert(p);

		return fb;
	}

    public List<FlightBooking> mine(Long userId) {
        List<FlightBooking> list = fbDao.findByUserId(userId);
        for (FlightBooking fb : list) {
            flightDao.findById(fb.getFlightId()).ifPresent(f -> {
                fb.setFlightAirline(f.getAirline());
                fb.setFlightDepartureCity(f.getDepartureCity());
                if (f.getDepartureTime() != null) {
                    fb.setFlightDepartureTime(f.getDepartureTime().toString());
                }
                if (f.getDestinationId() != null) {
                    destinationDao.findById(f.getDestinationId()).ifPresent(d -> fb.setFlightDestinationName(d.getName()));
                }
            });
        }
        return list;
    }

	@Transactional
	public boolean cancel(Long flightBookingId, Long userId) {
		int updated = fbDao.updateStatus(flightBookingId, userId, "CANCELLED");
		if (updated == 0)
			return false;

		List<Payment> originals = paymentDao.findByFlightBookingId(flightBookingId);
		boolean alreadyRefunded = originals.stream().anyMatch(p -> "REFUNDED".equals(p.getStatus()));
		if (alreadyRefunded)
			return true;

		BigDecimal refundAmount = originals.stream().filter(p -> "PAID".equals(p.getStatus())).map(Payment::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
			Payment refund = new Payment();
			refund.setBookingId(null);
			refund.setFlightBookingId(flightBookingId);
			refund.setActivityBookingId(null);
			refund.setReferenceType("FLIGHT");
			refund.setAmount(refundAmount);
			refund.setMethod("REFUND");
			refund.setCardLastFourDigitsEncrypted("****1234");
			refund.setStatus("REFUNDED");
			paymentDao.insert(refund);
		}
		return true;
	}
}