package com.mushroom.homestay.websocket;

import com.mushroom.homestay.dto.response.BookingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void notifyNewBooking(BookingResponse booking) {
        messagingTemplate.convertAndSend("/topic/bookings/new", booking);
        messagingTemplate.convertAndSend("/topic/admin/bookings", booking);
    }

    public void notifyBookingStatusChange(BookingResponse booking) {
        messagingTemplate.convertAndSend("/topic/bookings/status/" + booking.getId(), booking);
        messagingTemplate.convertAndSend("/topic/user/" + booking.getUserId() + "/bookings", booking);
        messagingTemplate.convertAndSend("/topic/admin/bookings", booking);
    }

    public void notifyRoomAvailabilityChange(Long roomId, boolean available) {
        messagingTemplate.convertAndSend("/topic/rooms/" + roomId + "/availability", 
                new RoomAvailabilityMessage(roomId, available));
    }

    public static class RoomAvailabilityMessage {
        public Long roomId;
        public boolean available;

        public RoomAvailabilityMessage(Long roomId, boolean available) {
            this.roomId = roomId;
            this.available = available;
        }
    }
}