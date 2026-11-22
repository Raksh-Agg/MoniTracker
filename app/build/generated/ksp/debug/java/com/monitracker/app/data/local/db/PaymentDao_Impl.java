package com.monitracker.app.data.local.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Boolean;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class PaymentDao_Impl implements PaymentDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PaymentEntity> __insertionAdapterOfPaymentEntity;

  private final EntityDeletionOrUpdateAdapter<PaymentEntity> __deletionAdapterOfPaymentEntity;

  private final EntityDeletionOrUpdateAdapter<PaymentEntity> __updateAdapterOfPaymentEntity;

  private final SharedSQLiteStatement __preparedStmtOfBackfillSender;

  private final SharedSQLiteStatement __preparedStmtOfBackfillSmsDate;

  private final SharedSQLiteStatement __preparedStmtOfRefreshGenericVendor;

  private final SharedSQLiteStatement __preparedStmtOfUpdateCategoryByVendor;

  private final SharedSQLiteStatement __preparedStmtOfDeleteBySmsRawHash;

  private final SharedSQLiteStatement __preparedStmtOfDedupeBySmsRawHash;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllPayments;

  private final SharedSQLiteStatement __preparedStmtOfSetExcluded;

  private final SharedSQLiteStatement __preparedStmtOfExcludeUnknownSenders;

  private final SharedSQLiteStatement __preparedStmtOfApplyVendorCategoryToMerchantKey;

  private final SharedSQLiteStatement __preparedStmtOfSetHighlighted;

  private final SharedSQLiteStatement __preparedStmtOfUpdateVendor;

  private final SharedSQLiteStatement __preparedStmtOfUpdateCategoryById;

  private final SharedSQLiteStatement __preparedStmtOfUpdateNotesById;

  public PaymentDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPaymentEntity = new EntityInsertionAdapter<PaymentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `payments` (`id`,`vendor`,`amount`,`type`,`category`,`timestamp`,`smsRaw`,`smsRawHash`,`sender`,`smsDate`,`paymentMethod`,`notes`,`isExcluded`,`institution`,`accountMask`,`rawMerchant`,`merchantName`,`upiVpa`,`referenceId`,`availableBalance`,`isSelfTransfer`,`isReversed`,`reversesTxnId`,`senderUnknown`,`confidence`,`txnId`,`merchantKey`,`isHighlighted`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PaymentEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getVendor());
        statement.bindDouble(3, entity.getAmount());
        statement.bindString(4, entity.getType());
        statement.bindString(5, entity.getCategory());
        statement.bindLong(6, entity.getTimestamp());
        statement.bindString(7, entity.getSmsRaw());
        statement.bindLong(8, entity.getSmsRawHash());
        statement.bindString(9, entity.getSender());
        if (entity.getSmsDate() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getSmsDate());
        }
        statement.bindString(11, entity.getPaymentMethod());
        statement.bindString(12, entity.getNotes());
        final int _tmp = entity.isExcluded() ? 1 : 0;
        statement.bindLong(13, _tmp);
        if (entity.getInstitution() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getInstitution());
        }
        statement.bindString(15, entity.getAccountMask());
        if (entity.getRawMerchant() == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.getRawMerchant());
        }
        if (entity.getMerchantName() == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.getMerchantName());
        }
        if (entity.getUpiVpa() == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, entity.getUpiVpa());
        }
        if (entity.getReferenceId() == null) {
          statement.bindNull(19);
        } else {
          statement.bindString(19, entity.getReferenceId());
        }
        if (entity.getAvailableBalance() == null) {
          statement.bindNull(20);
        } else {
          statement.bindDouble(20, entity.getAvailableBalance());
        }
        final int _tmp_1 = entity.isSelfTransfer() ? 1 : 0;
        statement.bindLong(21, _tmp_1);
        final int _tmp_2 = entity.isReversed() ? 1 : 0;
        statement.bindLong(22, _tmp_2);
        if (entity.getReversesTxnId() == null) {
          statement.bindNull(23);
        } else {
          statement.bindString(23, entity.getReversesTxnId());
        }
        final int _tmp_3 = entity.getSenderUnknown() ? 1 : 0;
        statement.bindLong(24, _tmp_3);
        statement.bindDouble(25, entity.getConfidence());
        statement.bindString(26, entity.getTxnId());
        statement.bindString(27, entity.getMerchantKey());
        final int _tmp_4 = entity.isHighlighted() ? 1 : 0;
        statement.bindLong(28, _tmp_4);
      }
    };
    this.__deletionAdapterOfPaymentEntity = new EntityDeletionOrUpdateAdapter<PaymentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `payments` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PaymentEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfPaymentEntity = new EntityDeletionOrUpdateAdapter<PaymentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `payments` SET `id` = ?,`vendor` = ?,`amount` = ?,`type` = ?,`category` = ?,`timestamp` = ?,`smsRaw` = ?,`smsRawHash` = ?,`sender` = ?,`smsDate` = ?,`paymentMethod` = ?,`notes` = ?,`isExcluded` = ?,`institution` = ?,`accountMask` = ?,`rawMerchant` = ?,`merchantName` = ?,`upiVpa` = ?,`referenceId` = ?,`availableBalance` = ?,`isSelfTransfer` = ?,`isReversed` = ?,`reversesTxnId` = ?,`senderUnknown` = ?,`confidence` = ?,`txnId` = ?,`merchantKey` = ?,`isHighlighted` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PaymentEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getVendor());
        statement.bindDouble(3, entity.getAmount());
        statement.bindString(4, entity.getType());
        statement.bindString(5, entity.getCategory());
        statement.bindLong(6, entity.getTimestamp());
        statement.bindString(7, entity.getSmsRaw());
        statement.bindLong(8, entity.getSmsRawHash());
        statement.bindString(9, entity.getSender());
        if (entity.getSmsDate() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getSmsDate());
        }
        statement.bindString(11, entity.getPaymentMethod());
        statement.bindString(12, entity.getNotes());
        final int _tmp = entity.isExcluded() ? 1 : 0;
        statement.bindLong(13, _tmp);
        if (entity.getInstitution() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getInstitution());
        }
        statement.bindString(15, entity.getAccountMask());
        if (entity.getRawMerchant() == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.getRawMerchant());
        }
        if (entity.getMerchantName() == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.getMerchantName());
        }
        if (entity.getUpiVpa() == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, entity.getUpiVpa());
        }
        if (entity.getReferenceId() == null) {
          statement.bindNull(19);
        } else {
          statement.bindString(19, entity.getReferenceId());
        }
        if (entity.getAvailableBalance() == null) {
          statement.bindNull(20);
        } else {
          statement.bindDouble(20, entity.getAvailableBalance());
        }
        final int _tmp_1 = entity.isSelfTransfer() ? 1 : 0;
        statement.bindLong(21, _tmp_1);
        final int _tmp_2 = entity.isReversed() ? 1 : 0;
        statement.bindLong(22, _tmp_2);
        if (entity.getReversesTxnId() == null) {
          statement.bindNull(23);
        } else {
          statement.bindString(23, entity.getReversesTxnId());
        }
        final int _tmp_3 = entity.getSenderUnknown() ? 1 : 0;
        statement.bindLong(24, _tmp_3);
        statement.bindDouble(25, entity.getConfidence());
        statement.bindString(26, entity.getTxnId());
        statement.bindString(27, entity.getMerchantKey());
        final int _tmp_4 = entity.isHighlighted() ? 1 : 0;
        statement.bindLong(28, _tmp_4);
        statement.bindLong(29, entity.getId());
      }
    };
    this.__preparedStmtOfBackfillSender = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET sender = ? WHERE smsRawHash = ? AND sender = ''";
        return _query;
      }
    };
    this.__preparedStmtOfBackfillSmsDate = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET smsDate = ? WHERE smsRawHash = ? AND smsDate IS NULL";
        return _query;
      }
    };
    this.__preparedStmtOfRefreshGenericVendor = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET vendor = ? WHERE smsRawHash = ? AND LOWER(vendor) IN ('unknown', 'bank')";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateCategoryByVendor = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET category = ? WHERE vendor LIKE '%' || ? || '%' AND (category = 'Uncategorized' OR category = '')";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteBySmsRawHash = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM payments WHERE smsRawHash = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDedupeBySmsRawHash = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM payments WHERE id NOT IN (SELECT MIN(id) FROM payments GROUP BY smsRawHash)";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM payments WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllPayments = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM payments";
        return _query;
      }
    };
    this.__preparedStmtOfSetExcluded = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET isExcluded = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfExcludeUnknownSenders = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET isExcluded = 1 WHERE senderUnknown = 1 AND isExcluded = 0";
        return _query;
      }
    };
    this.__preparedStmtOfApplyVendorCategoryToMerchantKey = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET vendor = ?, category = ? WHERE merchantKey = ? AND merchantKey != '' AND id != ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetHighlighted = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET isHighlighted = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateVendor = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET vendor = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateCategoryById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET category = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateNotesById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET notes = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final PaymentEntity payment, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPaymentEntity.insertAndReturnId(payment);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final PaymentEntity payment, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfPaymentEntity.handle(payment);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final PaymentEntity payment, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfPaymentEntity.handle(payment);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object backfillSender(final int hash, final String sender,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfBackfillSender.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, sender);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, hash);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfBackfillSender.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object backfillSmsDate(final int hash, final long smsDate,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfBackfillSmsDate.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, smsDate);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, hash);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfBackfillSmsDate.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object refreshGenericVendor(final int hash, final String vendor,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfRefreshGenericVendor.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, vendor);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, hash);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfRefreshGenericVendor.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateCategoryByVendor(final String vendor, final String category,
      final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateCategoryByVendor.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, category);
        _argIndex = 2;
        _stmt.bindString(_argIndex, vendor);
        try {
          __db.beginTransaction();
          try {
            final Integer _result = _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateCategoryByVendor.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteBySmsRawHash(final int smsRawHash,
      final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteBySmsRawHash.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, smsRawHash);
        try {
          __db.beginTransaction();
          try {
            final Integer _result = _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteBySmsRawHash.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object dedupeBySmsRawHash(final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDedupeBySmsRawHash.acquire();
        try {
          __db.beginTransaction();
          try {
            final Integer _result = _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDedupeBySmsRawHash.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllPayments(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllPayments.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllPayments.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setExcluded(final long id, final boolean excluded,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetExcluded.acquire();
        int _argIndex = 1;
        final int _tmp = excluded ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSetExcluded.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object excludeUnknownSenders(final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfExcludeUnknownSenders.acquire();
        try {
          __db.beginTransaction();
          try {
            final Integer _result = _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfExcludeUnknownSenders.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object applyVendorCategoryToMerchantKey(final String key, final String vendor,
      final String category, final long excludeId,
      final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfApplyVendorCategoryToMerchantKey.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, vendor);
        _argIndex = 2;
        _stmt.bindString(_argIndex, category);
        _argIndex = 3;
        _stmt.bindString(_argIndex, key);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, excludeId);
        try {
          __db.beginTransaction();
          try {
            final Integer _result = _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfApplyVendorCategoryToMerchantKey.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setHighlighted(final long id, final boolean highlighted,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetHighlighted.acquire();
        int _argIndex = 1;
        final int _tmp = highlighted ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSetHighlighted.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateVendor(final long id, final String vendor,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateVendor.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, vendor);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateVendor.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateCategoryById(final long id, final String category,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateCategoryById.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, category);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateCategoryById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateNotesById(final long id, final String notes,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateNotesById.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, notes);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateNotesById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<PaymentEntity>> getAllPayments() {
    final String _sql = "SELECT * FROM payments ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"payments"}, new Callable<List<PaymentEntity>>() {
      @Override
      @NonNull
      public List<PaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final List<PaymentEntity> _result = new ArrayList<PaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllOnce(final Continuation<? super List<PaymentEntity>> $completion) {
    final String _sql = "SELECT * FROM payments ORDER BY timestamp ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PaymentEntity>>() {
      @Override
      @NonNull
      public List<PaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final List<PaymentEntity> _result = new ArrayList<PaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getPaymentById(final long id,
      final Continuation<? super PaymentEntity> $completion) {
    final String _sql = "SELECT * FROM payments WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PaymentEntity>() {
      @Override
      @Nullable
      public PaymentEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final PaymentEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _result = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<PaymentEntity> getPaymentByIdFlow(final long id) {
    final String _sql = "SELECT * FROM payments WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"payments"}, new Callable<PaymentEntity>() {
      @Override
      @Nullable
      public PaymentEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final PaymentEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _result = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<PaymentEntity>> getRecentPayments(final int limit) {
    final String _sql = "SELECT * FROM payments ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"payments"}, new Callable<List<PaymentEntity>>() {
      @Override
      @NonNull
      public List<PaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final List<PaymentEntity> _result = new ArrayList<PaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<PaymentEntity>> searchPayments(final String query) {
    final String _sql = "SELECT * FROM payments WHERE vendor LIKE '%' || ? || '%' OR notes LIKE '%' || ? || '%' ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"payments"}, new Callable<List<PaymentEntity>>() {
      @Override
      @NonNull
      public List<PaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final List<PaymentEntity> _result = new ArrayList<PaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<PaymentEntity>> getPaymentsByType(final String type) {
    final String _sql = "SELECT * FROM payments WHERE type = ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, type);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"payments"}, new Callable<List<PaymentEntity>>() {
      @Override
      @NonNull
      public List<PaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final List<PaymentEntity> _result = new ArrayList<PaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getTotalDebit(final long from, final long to,
      final Continuation<? super Double> $completion) {
    final String _sql = "SELECT SUM(amount) FROM payments WHERE type = 'DEBIT' AND isExcluded = 0 AND timestamp >= ? AND timestamp <= ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, from);
    _argIndex = 2;
    _statement.bindLong(_argIndex, to);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Double>() {
      @Override
      @Nullable
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final Double _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getDouble(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getTotalCredit(final long from, final long to,
      final Continuation<? super Double> $completion) {
    final String _sql = "SELECT SUM(amount) FROM payments WHERE type = 'CREDIT' AND isExcluded = 0 AND timestamp >= ? AND timestamp <= ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, from);
    _argIndex = 2;
    _statement.bindLong(_argIndex, to);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Double>() {
      @Override
      @Nullable
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final Double _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getDouble(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getCategorySummary(final long from, final long to,
      final Continuation<? super List<CategoryTotal>> $completion) {
    final String _sql = "SELECT category, SUM(amount) as total FROM payments WHERE type = 'DEBIT' AND isExcluded = 0 AND timestamp >= ? AND timestamp <= ? GROUP BY category ORDER BY total DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, from);
    _argIndex = 2;
    _statement.bindLong(_argIndex, to);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CategoryTotal>>() {
      @Override
      @NonNull
      public List<CategoryTotal> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCategory = 0;
          final int _cursorIndexOfTotal = 1;
          final List<CategoryTotal> _result = new ArrayList<CategoryTotal>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CategoryTotal _item;
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final double _tmpTotal;
            _tmpTotal = _cursor.getDouble(_cursorIndexOfTotal);
            _item = new CategoryTotal(_tmpCategory,_tmpTotal);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getCreditCategorySummary(final long from, final long to,
      final Continuation<? super List<CategoryTotal>> $completion) {
    final String _sql = "SELECT category, SUM(amount) as total FROM payments WHERE type = 'CREDIT' AND isExcluded = 0 AND timestamp >= ? AND timestamp <= ? GROUP BY category ORDER BY total DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, from);
    _argIndex = 2;
    _statement.bindLong(_argIndex, to);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CategoryTotal>>() {
      @Override
      @NonNull
      public List<CategoryTotal> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCategory = 0;
          final int _cursorIndexOfTotal = 1;
          final List<CategoryTotal> _result = new ArrayList<CategoryTotal>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CategoryTotal _item;
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final double _tmpTotal;
            _tmpTotal = _cursor.getDouble(_cursorIndexOfTotal);
            _item = new CategoryTotal(_tmpCategory,_tmpTotal);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<PaymentEntity>> getPaymentsByCategory(final String category, final long from,
      final long to) {
    final String _sql = "SELECT * FROM payments WHERE category = ? AND timestamp >= ? AND timestamp <= ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    _argIndex = 2;
    _statement.bindLong(_argIndex, from);
    _argIndex = 3;
    _statement.bindLong(_argIndex, to);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"payments"}, new Callable<List<PaymentEntity>>() {
      @Override
      @NonNull
      public List<PaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final List<PaymentEntity> _result = new ArrayList<PaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getTransactionCount(final long from, final long to,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM payments WHERE isExcluded = 0 AND timestamp >= ? AND timestamp <= ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, from);
    _argIndex = 2;
    _statement.bindLong(_argIndex, to);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object existsBySmsRawHash(final int smsRawHash,
      final Continuation<? super Boolean> $completion) {
    final String _sql = "SELECT COUNT(*) FROM payments WHERE smsRawHash = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, smsRawHash);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Boolean>() {
      @Override
      @NonNull
      public Boolean call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Boolean _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp != 0;
          } else {
            _result = false;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getBySmsRawHash(final int smsRawHash,
      final Continuation<? super List<PaymentEntity>> $completion) {
    final String _sql = "SELECT * FROM payments WHERE smsRawHash = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, smsRawHash);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PaymentEntity>>() {
      @Override
      @NonNull
      public List<PaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final List<PaymentEntity> _result = new ArrayList<PaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object countAll(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM payments";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getNotesJsonCandidates(
      final Continuation<? super List<PaymentEntity>> $completion) {
    final String _sql = "SELECT * FROM payments WHERE notes LIKE '\"vendor\"%'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PaymentEntity>>() {
      @Override
      @NonNull
      public List<PaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final List<PaymentEntity> _result = new ArrayList<PaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getMajorityVendor(final String key,
      final Continuation<? super String> $completion) {
    final String _sql = "SELECT vendor FROM payments WHERE merchantKey = ? AND merchantKey != '' AND vendor != '' AND vendor != 'Unknown' GROUP BY vendor ORDER BY COUNT(*) DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, key);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<String>() {
      @Override
      @Nullable
      public String call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final String _result;
          if (_cursor.moveToFirst()) {
            if (_cursor.isNull(0)) {
              _result = null;
            } else {
              _result = _cursor.getString(0);
            }
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getMajorityCategory(final String key,
      final Continuation<? super String> $completion) {
    final String _sql = "SELECT category FROM payments WHERE merchantKey = ? AND merchantKey != '' AND category != '' AND category != 'Uncategorized' GROUP BY category ORDER BY COUNT(*) DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, key);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<String>() {
      @Override
      @Nullable
      public String call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final String _result;
          if (_cursor.moveToFirst()) {
            if (_cursor.isNull(0)) {
              _result = null;
            } else {
              _result = _cursor.getString(0);
            }
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getPastByMerchantKey(final String key, final long excludeId,
      final Continuation<? super List<PaymentEntity>> $completion) {
    final String _sql = "SELECT * FROM payments WHERE merchantKey = ? AND merchantKey != '' AND id != ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, key);
    _argIndex = 2;
    _statement.bindLong(_argIndex, excludeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PaymentEntity>>() {
      @Override
      @NonNull
      public List<PaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final List<PaymentEntity> _result = new ArrayList<PaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLastHighlighted(final Continuation<? super PaymentEntity> $completion) {
    final String _sql = "SELECT * FROM payments WHERE isHighlighted = 1 ORDER BY timestamp DESC, id DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PaymentEntity>() {
      @Override
      @Nullable
      public PaymentEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVendor = CursorUtil.getColumnIndexOrThrow(_cursor, "vendor");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfSmsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRaw");
          final int _cursorIndexOfSmsRawHash = CursorUtil.getColumnIndexOrThrow(_cursor, "smsRawHash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfSmsDate = CursorUtil.getColumnIndexOrThrow(_cursor, "smsDate");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfInstitution = CursorUtil.getColumnIndexOrThrow(_cursor, "institution");
          final int _cursorIndexOfAccountMask = CursorUtil.getColumnIndexOrThrow(_cursor, "accountMask");
          final int _cursorIndexOfRawMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "rawMerchant");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfUpiVpa = CursorUtil.getColumnIndexOrThrow(_cursor, "upiVpa");
          final int _cursorIndexOfReferenceId = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceId");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfIsSelfTransfer = CursorUtil.getColumnIndexOrThrow(_cursor, "isSelfTransfer");
          final int _cursorIndexOfIsReversed = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversed");
          final int _cursorIndexOfReversesTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "reversesTxnId");
          final int _cursorIndexOfSenderUnknown = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUnknown");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfMerchantKey = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantKey");
          final int _cursorIndexOfIsHighlighted = CursorUtil.getColumnIndexOrThrow(_cursor, "isHighlighted");
          final PaymentEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpVendor;
            _tmpVendor = _cursor.getString(_cursorIndexOfVendor);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpSmsRaw;
            _tmpSmsRaw = _cursor.getString(_cursorIndexOfSmsRaw);
            final int _tmpSmsRawHash;
            _tmpSmsRawHash = _cursor.getInt(_cursorIndexOfSmsRawHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final Long _tmpSmsDate;
            if (_cursor.isNull(_cursorIndexOfSmsDate)) {
              _tmpSmsDate = null;
            } else {
              _tmpSmsDate = _cursor.getLong(_cursorIndexOfSmsDate);
            }
            final String _tmpPaymentMethod;
            _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpIsExcluded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp != 0;
            final String _tmpInstitution;
            if (_cursor.isNull(_cursorIndexOfInstitution)) {
              _tmpInstitution = null;
            } else {
              _tmpInstitution = _cursor.getString(_cursorIndexOfInstitution);
            }
            final String _tmpAccountMask;
            _tmpAccountMask = _cursor.getString(_cursorIndexOfAccountMask);
            final String _tmpRawMerchant;
            if (_cursor.isNull(_cursorIndexOfRawMerchant)) {
              _tmpRawMerchant = null;
            } else {
              _tmpRawMerchant = _cursor.getString(_cursorIndexOfRawMerchant);
            }
            final String _tmpMerchantName;
            if (_cursor.isNull(_cursorIndexOfMerchantName)) {
              _tmpMerchantName = null;
            } else {
              _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            }
            final String _tmpUpiVpa;
            if (_cursor.isNull(_cursorIndexOfUpiVpa)) {
              _tmpUpiVpa = null;
            } else {
              _tmpUpiVpa = _cursor.getString(_cursorIndexOfUpiVpa);
            }
            final String _tmpReferenceId;
            if (_cursor.isNull(_cursorIndexOfReferenceId)) {
              _tmpReferenceId = null;
            } else {
              _tmpReferenceId = _cursor.getString(_cursorIndexOfReferenceId);
            }
            final Double _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getDouble(_cursorIndexOfAvailableBalance);
            }
            final boolean _tmpIsSelfTransfer;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSelfTransfer);
            _tmpIsSelfTransfer = _tmp_1 != 0;
            final boolean _tmpIsReversed;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsReversed);
            _tmpIsReversed = _tmp_2 != 0;
            final String _tmpReversesTxnId;
            if (_cursor.isNull(_cursorIndexOfReversesTxnId)) {
              _tmpReversesTxnId = null;
            } else {
              _tmpReversesTxnId = _cursor.getString(_cursorIndexOfReversesTxnId);
            }
            final boolean _tmpSenderUnknown;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfSenderUnknown);
            _tmpSenderUnknown = _tmp_3 != 0;
            final double _tmpConfidence;
            _tmpConfidence = _cursor.getDouble(_cursorIndexOfConfidence);
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpMerchantKey;
            _tmpMerchantKey = _cursor.getString(_cursorIndexOfMerchantKey);
            final boolean _tmpIsHighlighted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsHighlighted);
            _tmpIsHighlighted = _tmp_4 != 0;
            _result = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded,_tmpInstitution,_tmpAccountMask,_tmpRawMerchant,_tmpMerchantName,_tmpUpiVpa,_tmpReferenceId,_tmpAvailableBalance,_tmpIsSelfTransfer,_tmpIsReversed,_tmpReversesTxnId,_tmpSenderUnknown,_tmpConfidence,_tmpTxnId,_tmpMerchantKey,_tmpIsHighlighted);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getIdsByTimestampAsc(final Continuation<? super List<Long>> $completion) {
    final String _sql = "SELECT id FROM payments ORDER BY timestamp ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<Long> _result = new ArrayList<Long>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Long _item;
            _item = _cursor.getLong(0);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object countUncategorizedByVendor(final String vendor, final long excludeId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM payments WHERE vendor LIKE '%' || ? || '%' AND (category = 'Uncategorized' OR category = '') AND id != ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, vendor);
    _argIndex = 2;
    _statement.bindLong(_argIndex, excludeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object setHighlightedForIds(final List<Long> ids,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("UPDATE payments SET isHighlighted = 1 WHERE id IN (");
        final int _inputSize = ids.size();
        StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
        _stringBuilder.append(")");
        final String _sql = _stringBuilder.toString();
        final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
        int _argIndex = 1;
        for (long _item : ids) {
          _stmt.bindLong(_argIndex, _item);
          _argIndex++;
        }
        __db.beginTransaction();
        try {
          _stmt.executeUpdateDelete();
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
