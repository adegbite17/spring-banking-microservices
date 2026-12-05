package com.bankingapp.notificationservice.service;

import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SmsDispatcher {

    private static final Logger log = LoggerFactory.getLogger(SmsDispatcher.class);

    private final String fromNumber;

    public SmsDispatcher(@Value("${twilio.phone-number}") String fromNumber) {
        this.fromNumber = fromNumber;
    }

    public void send(String to, String body) {
        try {
            Message.creator(new PhoneNumber(to), new PhoneNumber(fromNumber), body).create();
            log.info("sms sent to={}", to);
        } catch (Exception e) {
            log.error("failed to send sms to={}, reason={}", to, e.getMessage());
        }
    }
}
