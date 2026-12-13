package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import br.com.nevvesdev.cryptoset.payment.domain.AmountBelowBitcoinPrecisionException;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentStateConflictException;
import br.com.nevvesdev.cryptoset.payment.application.PaymentRequestNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {
		PaymentRequestController.class,
		SimulatedBlockchainController.class
})
public class PaymentRequestExceptionHandler {

	@ExceptionHandler(AmountBelowBitcoinPrecisionException.class)
	public ResponseEntity<ProblemDetail> handleAmountBelowBitcoinPrecision(
			AmountBelowBitcoinPrecisionException exception
	) {
		HttpStatusCode status = HttpStatusCode.valueOf(422);
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				status,
				exception.getMessage()
		);
		problem.setTitle("Valor de cobrança não suportado");
		return ResponseEntity.status(status).body(problem);
	}

	@ExceptionHandler(PaymentRequestNotFoundException.class)
	public ResponseEntity<ProblemDetail> handlePaymentRequestNotFound(PaymentRequestNotFoundException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Cobrança não encontrada");
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
	}

	@ExceptionHandler(PaymentStateConflictException.class)
	public ResponseEntity<ProblemDetail> handlePaymentStateConflict(PaymentStateConflictException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
		problem.setTitle("Conflito no estado do pagamento");
		return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
	}
}
