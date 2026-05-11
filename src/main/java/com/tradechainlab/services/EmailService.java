package com.tradechainlab.services;

import java.math.BigDecimal;

public interface EmailService {

    void sendConfirmationEmail(String to, String username, String token);

    void sendDepositConfirmationEmail(String to, String username, String token,
                                      BigDecimal amount, String currency);
}