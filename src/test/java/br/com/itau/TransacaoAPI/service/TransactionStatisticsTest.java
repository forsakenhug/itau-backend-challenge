package br.com.itau.TransacaoAPI.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.itau.TransacaoAPI.model.Transaction;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class TransactionStatisticsTest {
    private final MutableClock clock = new MutableClock(Instant.parse("2026-06-05T18:00:00Z"));
    private final TransactionService transactions = new TransactionService(clock, 60);
    private final StatisticService statistics = new StatisticService(transactions);

    @Test
    void aggregatesValidAmountsUsingOneWindowAndKeepsEqualTimestamps() {
        assertThat(transactions.addTransaction(transaction("10.10", -59))).isTrue();
        assertThat(transactions.addTransaction(transaction("20.20", -59))).isTrue();
        assertThat(transactions.addTransaction(transaction("100.00", -60))).isTrue();
        assertThat(transactions.addTransaction(transaction("99", -120))).isTrue();

        var result = statistics.calculate();
        assertThat(result.count()).isEqualTo(2);
        assertThat(result.sum()).isEqualByComparingTo("30.30");
        assertThat(result.avg()).isEqualByComparingTo("15.15");
        assertThat(result.min()).isEqualByComparingTo("10.10");
        assertThat(result.max()).isEqualByComparingTo("20.20");

        clock.now = clock.instant().plusSeconds(1);
        assertThat(statistics.calculate().count()).isZero();
    }

    @Test
    void rejectsInvalidTransactionsAndClearsValidOnes() {
        assertThat(transactions.addTransaction(transaction("-0.01", 0))).isFalse();
        assertThat(transactions.addTransaction(transaction("1.00", 1))).isFalse();
        assertThat(statistics.calculate().count()).isZero();

        assertThat(transactions.addTransaction(transaction("0.00", 0))).isTrue();
        assertThat(statistics.calculate().count()).isEqualTo(1);
        transactions.clear();
        assertThat(statistics.calculate().sum()).isEqualByComparingTo("0");
    }

    private Transaction transaction(String value, long offsetSeconds) {
        return new Transaction(new BigDecimal(value),
                OffsetDateTime.ofInstant(clock.instant().plusSeconds(offsetSeconds), ZoneOffset.ofHours(-3)));
    }

    private static class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant now) {
            this.now = now;
        }

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        @Override public Instant instant() { return now; }
    }
}
