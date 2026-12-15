package br.com.nevvesdev.cryptoset.settlement.adapter.in.web;

import br.com.nevvesdev.cryptoset.settlement.application.port.in.SettlementNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = SettlementController.class)
public class SettlementExceptionHandler {

	@ExceptionHandler(SettlementNotFoundException.class)
	public ResponseEntity<ProblemDetail> handleSettlementNotFound(SettlementNotFoundException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Liquidação não encontrada");
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
	}
}
