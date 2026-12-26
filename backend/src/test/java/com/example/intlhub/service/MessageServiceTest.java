package com.example.intlhub.service;

import com.example.intlhub.dto.MessageRequest;
import com.example.intlhub.dto.MessageResponse;
import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.entity.Message;
import com.example.intlhub.entity.User;
import com.example.intlhub.exception.ApiException;
import com.example.intlhub.mapper.MessageMapper;
import com.example.intlhub.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// AI-assisted: unit tests for MessageService (no self messages, receiver must exist, sender from token, read rules)
class MessageServiceTest {

    private MessageMapper messageMapper;
    private UserMapper userMapper;
    private MessageService service;

    @BeforeEach
    void setUp() {
        messageMapper = Mockito.mock(MessageMapper.class);
        userMapper = Mockito.mock(UserMapper.class);
        service = new MessageService(messageMapper, userMapper);
    }

    private Message message(Long id, Long senderId, Long receiverId, boolean read) {
        Message m = new Message();
        m.setId(id);
        m.setSenderId(senderId);
        m.setReceiverId(receiverId);
        m.setContent("Hello");
        m.setIsRead(read);
        return m;
    }

    @Test
    void sendToYourselfIsRejected() {
        ApiException ex = assertThrows(ApiException.class, () -> service.send(1L, new MessageRequest(1L, "Hi")));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        Mockito.verify(messageMapper, Mockito.never()).insert(Mockito.any());
    }

    @Test
    void sendToMissingUserReturnsNotFound() {
        Mockito.when(userMapper.findById(2L)).thenReturn(null);

        ApiException ex = assertThrows(ApiException.class, () -> service.send(1L, new MessageRequest(2L, "Hi")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void sendUsesSenderFromTokenAndTrimsContent() {
        Mockito.when(userMapper.findById(2L)).thenReturn(new User());
        Mockito.doAnswer(invocation -> {
            ((Message) invocation.getArgument(0)).setId(7L);
            return 1;
        }).when(messageMapper).insert(Mockito.any(Message.class));
        Mockito.when(messageMapper.findById(7L)).thenReturn(message(7L, 1L, 2L, false));

        MessageResponse response = service.send(1L, new MessageRequest(2L, "  Hi there  "));

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        Mockito.verify(messageMapper).insert(captor.capture());
        assertEquals(1L, captor.getValue().getSenderId());
        assertEquals(2L, captor.getValue().getReceiverId());
        assertEquals("Hi there", captor.getValue().getContent());
        assertEquals(7L, response.id());
    }

    @Test
    void inboxLimitsPageSizeAndComputesOffset() {
        Mockito.when(messageMapper.findInbox(1L, 50, 100)).thenReturn(List.of(message(1L, 2L, 1L, false)));
        Mockito.when(messageMapper.countInbox(1L)).thenReturn(101L);

        PageResponse<MessageResponse> page = service.inbox(1L, 3, 1000);

        assertEquals(50, page.size());
        assertEquals(3, page.page());
        assertEquals(101L, page.total());
        assertEquals(1, page.items().size());
    }

    @Test
    void unreadCountComesFromTheMapper() {
        Mockito.when(messageMapper.countUnread(1L)).thenReturn(4L);

        assertEquals(4L, service.unreadCount(1L));
    }

    @Test
    void markReadByReceiverUpdatesTheMessage() {
        Mockito.when(messageMapper.findById(5L)).thenReturn(message(5L, 2L, 1L, false));

        service.markRead(5L, 1L);

        Mockito.verify(messageMapper).markRead(5L);
    }

    @Test
    void markReadTwiceDoesNothingTheSecondTime() {
        Mockito.when(messageMapper.findById(5L)).thenReturn(message(5L, 2L, 1L, true));

        service.markRead(5L, 1L);

        Mockito.verify(messageMapper, Mockito.never()).markRead(Mockito.anyLong());
    }

    @Test
    void markReadOfSomeoneElsesMessageLooksLikeNotFound() {
        Mockito.when(messageMapper.findById(5L)).thenReturn(message(5L, 2L, 3L, false));

        ApiException ex = assertThrows(ApiException.class, () -> service.markRead(5L, 1L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        Mockito.verify(messageMapper, Mockito.never()).markRead(Mockito.anyLong());
    }

    @Test
    void markReadOfMissingMessageReturnsNotFound() {
        Mockito.when(messageMapper.findById(99L)).thenReturn(null);

        ApiException ex = assertThrows(ApiException.class, () -> service.markRead(99L, 1L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}
