package br.com.nevvesdev.cryptoset.payment.application.port.out;

import br.com.nevvesdev.cryptoset.payment.domain.BtcBrlExchangeRate;

public interface ExchangeRateProvider {

	BtcBrlExchangeRate currentBtcBrlRate();
}
