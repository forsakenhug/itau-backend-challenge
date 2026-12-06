package br.com.itau.TransacaoAPI.service;

import br.com.itau.TransacaoAPI.model.Transaction;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {
    private final Clock clock;
    private final long windowSeconds;
    private final NavigableMap<Instant, List<Transaction>> transactions = new TreeMap<>();

    public TransactionService(Clock clock, @Value("${estatistica.janela-segundos:60}") long windowSeconds) {
        if (windowSeconds <= 0) {
            throw new IllegalArgumentException("A janela de estatísticas deve ser maior que zero");
        }
        this.clock = clock;
        this.windowSeconds = windowSeconds;
    }

    public synchronized boolean addTransaction(Transaction transaction) {
        Instant now = clock.instant();
        Instant timestamp = transaction.dataHora().toInstant();
        if (transaction.valor().signum() < 0 || timestamp.isAfter(now)) {
            return false;
        }

        Instant cutoff = now.minusSeconds(windowSeconds);
        removeExpired(cutoff);
        // Old transactions are valid inputs, but cannot contribute to the rolling window.
        if (timestamp.isAfter(cutoff)) {
            transactions.computeIfAbsent(timestamp, ignored -> new ArrayList<>()).add(transaction);
        }
        return true;
    }

    public synchronized void clear() {
        transactions.clear();
    }

    public synchronized List<Transaction> recentSnapshot() {
        Instant now = clock.instant();
        removeExpired(now.minusSeconds(windowSeconds));
        return transactions.headMap(now, true).values().stream().flatMap(List::stream).toList();
    }

    private void removeExpired(Instant cutoff) {
        transactions.headMap(cutoff, true).clear();
    }
}
