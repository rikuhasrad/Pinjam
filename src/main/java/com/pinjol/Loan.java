package com.pinjol;

import java.util.UUID;

/**
 * Representasi satu pinjaman aktif milik seorang player.
 */
public class Loan {

    private final UUID playerId;
    private double principal;      // pokok pinjaman
    private double totalDue;       // total yang harus dibayar (pokok + bunga)
    private double paidSoFar;      // sudah dibayar berapa
    private long dueTimestamp;     // kapan jatuh tempo (epoch millis)
    private boolean jailed;        // status: sedang dipenjara karena telat?
    private boolean fineTaken;     // sudah kena proses penalti otomatis?

    public Loan(UUID playerId, double principal, double totalDue, long dueTimestamp) {
        this.playerId = playerId;
        this.principal = principal;
        this.totalDue = totalDue;
        this.paidSoFar = 0;
        this.dueTimestamp = dueTimestamp;
        this.jailed = false;
        this.fineTaken = false;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public double getPrincipal() {
        return principal;
    }

    public double getTotalDue() {
        return totalDue;
    }

    public void setTotalDue(double totalDue) {
        this.totalDue = totalDue;
    }

    public double getPaidSoFar() {
        return paidSoFar;
    }

    public double getRemaining() {
        return Math.max(0, totalDue - paidSoFar);
    }

    public void addPayment(double amount) {
        this.paidSoFar += amount;
    }

    public long getDueTimestamp() {
        return dueTimestamp;
    }

    public boolean isOverdue() {
        return System.currentTimeMillis() > dueTimestamp;
    }

    public boolean isPaidOff() {
        return getRemaining() <= 0.0001;
    }

    public boolean isJailed() {
        return jailed;
    }

    public void setJailed(boolean jailed) {
        this.jailed = jailed;
    }

    public boolean isFineTaken() {
        return fineTaken;
    }

    public void setFineTaken(boolean fineTaken) {
        this.fineTaken = fineTaken;
    }
}
