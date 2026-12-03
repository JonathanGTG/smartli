package com.smartlib.service;

import com.smartlib.config.DatabaseConnection;
import com.smartlib.model.User;
import com.smartlib.exception.AccessDeniedException;
import com.smartlib.model.Permission;
import com.smartlib.dao.LoanDAO;
import com.smartlib.dao.ReservationDAO;
import com.smartlib.exception.BusinessRuleException;
import com.smartlib.model.ReservationReceipt;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Mengelola antrean buku dengan prinsip FIFO. */
public class ReservationService {

    public ReservationReceipt requestReservation(long memberId, long itemId)
            throws SQLException, BusinessRuleException {
        requireQueueAccess();
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                LoanDAO.MemberData member = LoanDAO.lockAndValidateMember(connection, memberId);
                if (!member.active()) throw new BusinessRuleException(member.message());
                if (LoanDAO.hasOverdueLoan(connection, memberId)) {
                    throw new BusinessRuleException(
                            "Anggota masih memiliki buku yang melewati jatuh tempo. Kembalikan buku terlambat terlebih dahulu sebelum mengajukan antrean.");
                }
                if (LoanDAO.hasUnpaidFine(connection, memberId)) {
                    throw new BusinessRuleException(
                            "Anggota masih memiliki denda yang belum dibayar sehingga tidak dapat mengajukan antrean.");
                }
                if (LoanDAO.hasActiveLoanForItem(connection, memberId, itemId)) {
                    throw new BusinessRuleException(
                            "Anggota sedang meminjam judul buku ini sehingga tidak dapat mengajukan antrean untuk judul yang sama.");
                }
                if (ReservationDAO.hasAvailableCopy(connection, itemId)) {
                    throw new BusinessRuleException("Buku masih tersedia. Silakan ajukan peminjaman langsung.");
                }
                if (ReservationDAO.hasReservedCopy(connection, itemId)) {
                    throw new BusinessRuleException(
                            "Buku sedang dalam status Dicadangkan sehingga tidak dapat diajukan antrean.");
                }
                if (!ReservationDAO.hasBorrowedCopy(connection, itemId)) {
                    throw new BusinessRuleException(
                            "Buku tidak dapat diajukan antrean karena tidak ada eksemplar yang sedang dipinjam (eksemplar berstatus rusak, hilang, atau kosong).");
                }
                if (ReservationDAO.hasActiveReservation(connection, memberId, itemId)) {
                    throw new BusinessRuleException("Anda sudah memiliki antrean aktif untuk judul buku ini.");
                }

                long reservationId = ReservationDAO.insertWaiting(connection, memberId, itemId);
                int position = ReservationDAO.getQueuePosition(connection, reservationId, itemId);
                connection.commit();
                return new ReservationReceipt(reservationId, position, "WAITING");
            } catch (Exception ex) {
                rollback(connection, ex);
                if (ex instanceof BusinessRuleException bre) throw bre;
                if (ex instanceof SQLException sqle) throw sqle;
                throw new SQLException("Gagal membuat antrean peminjaman.", ex);
            }
        }
    }

    public void cancelReservation(long memberId, long reservationId)
            throws SQLException, BusinessRuleException {
        requireQueueAccess();
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                ReservationDAO.ReservationData reservation =
                        ReservationDAO.lockReservation(connection, reservationId);
                if (reservation == null) throw new BusinessRuleException("Data antrean tidak ditemukan.");
                if (reservation.memberId() != memberId) {
                    throw new BusinessRuleException("Anda tidak berhak membatalkan antrean milik anggota lain.");
                }
                if (!"WAITING".equalsIgnoreCase(reservation.status())
                        && !"OFFERED".equalsIgnoreCase(reservation.status())) {
                    throw new BusinessRuleException("Antrean tidak dapat dibatalkan karena statusnya " + reservation.status() + ".");
                }

                ReservationDAO.markCancelled(connection, reservationId);
                if ("OFFERED".equalsIgnoreCase(reservation.status()) && reservation.offeredCopyId() != null) {
                    long copyId = reservation.offeredCopyId();
                    if (ReservationDAO.isCopyStillReserved(connection, copyId)) {
                        if (!LoanDAO.changeCopyStatus(connection, copyId, "RESERVED", "AVAILABLE")) {
                            throw new SQLException("Gagal melepaskan eksemplar dari penawaran antrean.");
                        }
                        ReservationDAO.offerNext(connection, reservation.itemId(), copyId);
                    }
                }
                connection.commit();
            } catch (Exception ex) {
                rollback(connection, ex);
                if (ex instanceof BusinessRuleException bre) throw bre;
                if (ex instanceof SQLException sqle) throw sqle;
                throw new SQLException("Gagal membatalkan antrean.", ex);
            }
        }
    }

    /**
     * Jalankan saat aplikasi dibuka dan secara berkala ketika menu antrean dibuka.
     * Penawaran yang lewat dari 24 jam diubah menjadi EXPIRED dan eksemplarnya
     * ditawarkan kepada anggota WAITING berikutnya.
     */
    public int processExpiredOffers() throws SQLException {
        requireQueueAccess();
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                List<ReservationDAO.ExpiredOffer> expired = ReservationDAO.findExpiredOffers(connection);
                int processed = 0;
                for (ReservationDAO.ExpiredOffer offer : expired) {
                    ReservationDAO.markExpired(connection, offer.reservationId());
                    if (ReservationDAO.isCopyStillReserved(connection, offer.copyId())) {
                        if (!LoanDAO.changeCopyStatus(connection, offer.copyId(), "RESERVED", "AVAILABLE")) {
                            throw new SQLException("Gagal melepaskan eksemplar dari penawaran kedaluwarsa.");
                        }
                        ReservationDAO.offerNext(connection, offer.itemId(), offer.copyId());
                    }
                    processed++;
                }
                connection.commit();
                return processed;
            } catch (Exception ex) {
                rollback(connection, ex);
                if (ex instanceof SQLException sqle) throw sqle;
                throw new SQLException("Gagal memproses penawaran antrean yang kedaluwarsa.", ex);
            }
        }
    }

    /**
     * Dipanggil saat eksemplar baru ditambahkan dengan status AVAILABLE atau
     * eksemplar rusak/hilang diperbaiki kembali menjadi AVAILABLE.
     */
    public Long offerAvailableCopyIfWaiting(long itemId, long copyId) throws SQLException {
        AuthService.getInstance().requirePermission(Permission.MANAGE_COLLECTION);
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                ReservationDAO.OfferData offer = ReservationDAO.offerNext(connection, itemId, copyId);
                connection.commit();
                return offer == null ? null : offer.reservationId();
            } catch (Exception ex) {
                rollback(connection, ex);
                if (ex instanceof SQLException sqle) throw sqle;
                throw new SQLException("Gagal menawarkan eksemplar tersedia ke antrean.", ex);
            }
        }
    }

    public int getQueuePosition(long reservationId, long itemId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return ReservationDAO.getQueuePosition(connection, reservationId, itemId);
        }
    }

    /** Antrean boleh diproses anggota (REQUEST_QUEUE) atau petugas/admin yang mewakili anggota (PROCESS_LOAN). */
    private static void requireQueueAccess() {
        AuthService auth = AuthService.getInstance();
        User user = auth.requireLogin();
        if (!user.hasPermission(Permission.REQUEST_QUEUE) && !user.hasPermission(Permission.PROCESS_LOAN)) {
            throw new AccessDeniedException("Role " + user.getRole().getLabel()
                    + " tidak berhak mengelola antrean.");
        }
    }

    private static void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }
}
