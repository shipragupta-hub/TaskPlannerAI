package com.taskplanner.ai.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.taskplanner.ai.data.local.entities.ReflectionEntity;
import java.lang.Class;
import java.lang.Exception;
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
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ReflectionDao_Impl implements ReflectionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ReflectionEntity> __insertionAdapterOfReflectionEntity;

  public ReflectionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfReflectionEntity = new EntityInsertionAdapter<ReflectionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `reflections` (`id`,`date`,`accomplishments`,`blockers`,`energyRating`,`focusRating`,`carriedTasks`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReflectionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getDate());
        statement.bindString(3, entity.getAccomplishments());
        statement.bindString(4, entity.getBlockers());
        statement.bindLong(5, entity.getEnergyRating());
        statement.bindLong(6, entity.getFocusRating());
        statement.bindString(7, entity.getCarriedTasks());
      }
    };
  }

  @Override
  public Object insertReflection(final ReflectionEntity reflection,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfReflectionEntity.insertAndReturnId(reflection);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ReflectionEntity>> getRecentReflections() {
    final String _sql = "SELECT * FROM reflections ORDER BY date DESC LIMIT 7";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"reflections"}, new Callable<List<ReflectionEntity>>() {
      @Override
      @NonNull
      public List<ReflectionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfAccomplishments = CursorUtil.getColumnIndexOrThrow(_cursor, "accomplishments");
          final int _cursorIndexOfBlockers = CursorUtil.getColumnIndexOrThrow(_cursor, "blockers");
          final int _cursorIndexOfEnergyRating = CursorUtil.getColumnIndexOrThrow(_cursor, "energyRating");
          final int _cursorIndexOfFocusRating = CursorUtil.getColumnIndexOrThrow(_cursor, "focusRating");
          final int _cursorIndexOfCarriedTasks = CursorUtil.getColumnIndexOrThrow(_cursor, "carriedTasks");
          final List<ReflectionEntity> _result = new ArrayList<ReflectionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReflectionEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpDate;
            _tmpDate = _cursor.getLong(_cursorIndexOfDate);
            final String _tmpAccomplishments;
            _tmpAccomplishments = _cursor.getString(_cursorIndexOfAccomplishments);
            final String _tmpBlockers;
            _tmpBlockers = _cursor.getString(_cursorIndexOfBlockers);
            final int _tmpEnergyRating;
            _tmpEnergyRating = _cursor.getInt(_cursorIndexOfEnergyRating);
            final int _tmpFocusRating;
            _tmpFocusRating = _cursor.getInt(_cursorIndexOfFocusRating);
            final String _tmpCarriedTasks;
            _tmpCarriedTasks = _cursor.getString(_cursorIndexOfCarriedTasks);
            _item = new ReflectionEntity(_tmpId,_tmpDate,_tmpAccomplishments,_tmpBlockers,_tmpEnergyRating,_tmpFocusRating,_tmpCarriedTasks);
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
  public Object getLatestReflection(final Continuation<? super ReflectionEntity> $completion) {
    final String _sql = "SELECT * FROM reflections ORDER BY date DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ReflectionEntity>() {
      @Override
      @Nullable
      public ReflectionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfAccomplishments = CursorUtil.getColumnIndexOrThrow(_cursor, "accomplishments");
          final int _cursorIndexOfBlockers = CursorUtil.getColumnIndexOrThrow(_cursor, "blockers");
          final int _cursorIndexOfEnergyRating = CursorUtil.getColumnIndexOrThrow(_cursor, "energyRating");
          final int _cursorIndexOfFocusRating = CursorUtil.getColumnIndexOrThrow(_cursor, "focusRating");
          final int _cursorIndexOfCarriedTasks = CursorUtil.getColumnIndexOrThrow(_cursor, "carriedTasks");
          final ReflectionEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpDate;
            _tmpDate = _cursor.getLong(_cursorIndexOfDate);
            final String _tmpAccomplishments;
            _tmpAccomplishments = _cursor.getString(_cursorIndexOfAccomplishments);
            final String _tmpBlockers;
            _tmpBlockers = _cursor.getString(_cursorIndexOfBlockers);
            final int _tmpEnergyRating;
            _tmpEnergyRating = _cursor.getInt(_cursorIndexOfEnergyRating);
            final int _tmpFocusRating;
            _tmpFocusRating = _cursor.getInt(_cursorIndexOfFocusRating);
            final String _tmpCarriedTasks;
            _tmpCarriedTasks = _cursor.getString(_cursorIndexOfCarriedTasks);
            _result = new ReflectionEntity(_tmpId,_tmpDate,_tmpAccomplishments,_tmpBlockers,_tmpEnergyRating,_tmpFocusRating,_tmpCarriedTasks);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
