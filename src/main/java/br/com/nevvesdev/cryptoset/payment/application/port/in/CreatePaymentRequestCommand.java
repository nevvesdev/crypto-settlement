package br.com.nevvesdev.cryptoset.payment.application.port.in;

import java.math.BigDecimal;

public record CreatePaymentRequestCommand(BigDecimal amountBrl) {
}
