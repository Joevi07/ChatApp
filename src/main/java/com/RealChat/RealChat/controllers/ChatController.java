package com.RealChat.RealChat.controllers;


import com.RealChat.RealChat.config.AppConstants;
import com.RealChat.RealChat.entities.Message;
import com.RealChat.RealChat.entities.Room;
import com.RealChat.RealChat.playload.MessageRequest;
import com.RealChat.RealChat.repositories.RoomRepository;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;


@Controller
@CrossOrigin(AppConstants.FRONT_END_BASE_URL)
public class ChatController {
    private RoomRepository roomRepository;

    public ChatController(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @MessageMapping("/sendMessage/{roomId}")
    @SendTo("/topic/room/{roomId}")
    public Message sendMessage( @DestinationVariable String roomId,@RequestBody MessageRequest request) throws Exception {
      Room room = roomRepository.findByRoomId(request.getRoomId());
      Message message = new Message();
      message.setContent(request.getContent());
      message.setSender(request.getSender());
      message.setTimeStamp(LocalDateTime.now());

      if(room!=null)
      {
          room.getMessages().add(message);
          roomRepository.save(room);
      }
      else {
          throw new RuntimeException("Room not found");
      }
      return message;
    }


}
