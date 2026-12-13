package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import br.com.nevvesdev.cryptoset.payment.domain.AmountBelowBitcoinPrecisionException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = PaymentRequestController.class)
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
}
