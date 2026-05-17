package com.neasden.jmsapp.listener;

import com.neasden.jmsapp.model.StatusMessage;
import com.neasden.jmsapp.service.StatusService;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.stereotype.Component;

@Component
public class SqsMessageListener {

    private final StatusService statusService;

    public SqsMessageListener(StatusService statusService) {
        this.statusService = statusService;
    }

    @SqsListener("mediamanager-queue")
    public void receiveMessage(StatusMessage message) {
        statusService.upsertStatus(message.id());
    }
}
