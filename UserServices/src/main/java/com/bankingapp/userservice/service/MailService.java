package com.bankingapp.userservice.service;

public interface MailService {
    void send(String to, String subject, String body);
}
