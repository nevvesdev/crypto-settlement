package br.com.nevvesdev.cryptoset.payment.domain;

public class AmountBelowBitcoinPrecisionException extends RuntimeException {

	public AmountBelowBitcoinPrecisionException() {
		super("O valor da cobrança é inferior à menor unidade de BTC suportada.");
	}
}
