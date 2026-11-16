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

  private final SharedSQLiteStatement __preparedStmtOfDedupeBySmsRawHash;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllPayments;

  private final SharedSQLiteStatement __preparedStmtOfSetExcluded;

  private final SharedSQLiteStatement __preparedStmtOfUpdateVendor;

  public PaymentDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPaymentEntity = new EntityInsertionAdapter<PaymentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `payments` (`id`,`vendor`,`amount`,`type`,`category`,`timestamp`,`smsRaw`,`smsRawHash`,`sender`,`smsDate`,`paymentMethod`,`notes`,`isExcluded`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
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
        return "UPDATE OR ABORT `payments` SET `id` = ?,`vendor` = ?,`amount` = ?,`type` = ?,`category` = ?,`timestamp` = ?,`smsRaw` = ?,`smsRawHash` = ?,`sender` = ?,`smsDate` = ?,`paymentMethod` = ?,`notes` = ?,`isExcluded` = ? WHERE `id` = ?";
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
        statement.bindLong(14, entity.getId());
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
    this.__preparedStmtOfUpdateVendor = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE payments SET vendor = ? WHERE id = ?";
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
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded);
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
            _result = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded);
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
            _result = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded);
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
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded);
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
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded);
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
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded);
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
            _item = new PaymentEntity(_tmpId,_tmpVendor,_tmpAmount,_tmpType,_tmpCategory,_tmpTimestamp,_tmpSmsRaw,_tmpSmsRawHash,_tmpSender,_tmpSmsDate,_tmpPaymentMethod,_tmpNotes,_tmpIsExcluded);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
