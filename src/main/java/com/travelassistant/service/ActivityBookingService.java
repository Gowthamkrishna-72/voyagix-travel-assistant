package com.travelassistant.service;

import com.travelassistant.dao.ActivityBookingDao;
import com.travelassistant.dao.ActivityDao;
import com.travelassistant.dao.DestinationDao;
import com.travelassistant.dao.PaymentDao;
import com.travelassistant.model.Activity;
import com.travelassistant.model.ActivityBooking;
import com.travelassistant.model.Payment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ActivityBookingService {

	private final ActivityBookingDao dao;
	private final ActivityDao activityDao;
	private final PaymentDao paymentDao;
	private final DestinationDao destinationDao;

    public ActivityBookingService(ActivityBookingDao d, ActivityDao a, PaymentDao p, DestinationDao destinationDao) {
        this.dao = d;
        this.activityDao = a;
        this.paymentDao = p;
        this.destinationDao = destinationDao;
    }

	@Transactional
	public ActivityBooking book(Long userId, Long activityId, LocalDate date, int qty) {
		if (qty < 1)
			throw new RuntimeException("Quantity must be >= 1");
		Activity a = activityDao.findById(activityId).orElseThrow(() -> new RuntimeException("Activity not found"));

		BigDecimal total = a.getPrice().multiply(BigDecimal.valueOf(qty));

		ActivityBooking ab = new ActivityBooking();
		ab.setBookingId(null);
		ab.setUserId(userId);
		ab.setActivityId(activityId);
		ab.setActivityDate(date != null ? date : LocalDate.now().plusDays(1));
		ab.setQuantity(qty);
		ab.setTotalAmount(total);
		ab.setStatus("CONFIRMED");

		Long id = dao.insert(ab);
		ab.setActivityBookingId(id);

		Payment p = new Payment();
		p.setBookingId(null);
		p.setFlightBookingId(null);
		p.setActivityBookingId(id); // the standalone activity row
		p.setReferenceType("ACTIVITY");
		p.setAmount(total);
		p.setMethod("SIMULATED");
		p.setCardLastFourDigitsEncrypted("****1234");
		p.setStatus("PAID");
		paymentDao.insert(p);

		return ab;
	}

	public List<ActivityBooking> mine(Long userId) {
        List<ActivityBooking> list = dao.findByUserId(userId);
        for (ActivityBooking ab : list) {
            activityDao.findById(ab.getActivityId()).ifPresent(a -> {
                ab.setActivityName(a.getName());
                ab.setActivityCategory(a.getCategory());
                ab.setActivityDurationHours(a.getDurationHours());
                if (a.getDestinationId() != null) {
                    destinationDao.findById(a.getDestinationId()).ifPresent(d -> ab.setDestinationName(d.getName()));
                }
            });
        }
        return list;
    }

	@Transactional
	public boolean cancel(Long activityBookingId, Long userId) {
		int updated = dao.updateStatus(activityBookingId, userId, "CANCELLED");
		if (updated == 0)
			return false;

		List<Payment> originals = paymentDao.findByActivityBookingId(activityBookingId);
		boolean alreadyRefunded = originals.stream().anyMatch(p -> "REFUNDED".equals(p.getStatus()));
		if (alreadyRefunded)
			return true;

		BigDecimal refundAmount = originals.stream().filter(p -> "PAID".equals(p.getStatus())).map(Payment::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
			Payment refund = new Payment();
			refund.setBookingId(null);
			refund.setFlightBookingId(null);
			refund.setActivityBookingId(activityBookingId);
			refund.setReferenceType("ACTIVITY");
			refund.setAmount(refundAmount);
			refund.setMethod("REFUND");
			refund.setCardLastFourDigitsEncrypted("****1234");
			refund.setStatus("REFUNDED");
			paymentDao.insert(refund);
		}
		return true;
	}
}