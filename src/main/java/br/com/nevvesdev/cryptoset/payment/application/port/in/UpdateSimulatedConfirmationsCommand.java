package br.com.nevvesdev.cryptoset.payment.application.port.in;

import java.util.UUID;

public record UpdateSimulatedConfirmationsCommand(UUID paymentRequestId, int confirmations) {
}
