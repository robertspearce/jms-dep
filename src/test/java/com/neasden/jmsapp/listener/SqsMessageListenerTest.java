package com.neasden.jmsapp.listener;

import com.neasden.jmsapp.model.StatusMessage;
import com.neasden.jmsapp.service.StatusService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SqsMessageListenerTest {

    @Mock
    private StatusService statusService;

    @InjectMocks
    private SqsMessageListener listener;

    @Test
    void receiveMessageShouldDelegateToService() {
        var message = new StatusMessage(99L);

        listener.receiveMessage(message);

        verify(statusService).upsertStatus(99L);
    }
}
