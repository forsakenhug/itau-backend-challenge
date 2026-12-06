package br.com.itau.TransacaoAPI.service;

import br.com.itau.TransacaoAPI.dto.StatisticResponse;
import br.com.itau.TransacaoAPI.model.Transaction;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StatisticService {
    private static final int AVERAGE_SCALE = 12;

    private final TransactionService transactionService;

    public StatisticService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public StatisticResponse calculate() {
        List<Transaction> transactions = transactionService.recentSnapshot();
        if (transactions.isEmpty()) {
            return StatisticResponse.empty();
        }

        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal min = transactions.getFirst().valor();
        BigDecimal max = min;
        for (Transaction transaction : transactions) {
            BigDecimal amount = transaction.valor();
            sum = sum.add(amount);
            min = min.min(amount);
            max = max.max(amount);
        }

        int count = transactions.size();
        BigDecimal average = sum.divide(BigDecimal.valueOf(count), AVERAGE_SCALE, RoundingMode.HALF_UP);
        return new StatisticResponse(count, sum, average, min, max);
    }
}
