package com.example.lobachevazon

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class UserDao_Impl(
  __db: RoomDatabase,
) : UserDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfUser: EntityInsertAdapter<User>

  private val __updateAdapterOfUser: EntityDeleteOrUpdateAdapter<User>
  init {
    this.__db = __db
    this.__insertAdapterOfUser = object : EntityInsertAdapter<User>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `users` (`id`,`login`,`password`,`fullName`,`isAdmin`,`avatarBase64`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: User) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.login)
        statement.bindText(3, entity.password)
        statement.bindText(4, entity.fullName)
        val _tmp: Int = if (entity.isAdmin) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        val _tmpAvatarBase64: String? = entity.avatarBase64
        if (_tmpAvatarBase64 == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpAvatarBase64)
        }
      }
    }
    this.__updateAdapterOfUser = object : EntityDeleteOrUpdateAdapter<User>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `users` SET `id` = ?,`login` = ?,`password` = ?,`fullName` = ?,`isAdmin` = ?,`avatarBase64` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: User) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.login)
        statement.bindText(3, entity.password)
        statement.bindText(4, entity.fullName)
        val _tmp: Int = if (entity.isAdmin) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        val _tmpAvatarBase64: String? = entity.avatarBase64
        if (_tmpAvatarBase64 == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpAvatarBase64)
        }
        statement.bindLong(7, entity.id.toLong())
      }
    }
  }

  public override suspend fun insertUser(user: User): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfUser.insert(_connection, user)
  }

  public override suspend fun updateUser(user: User): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfUser.handle(_connection, user)
  }

  public override suspend fun getAllUsers(): List<User> {
    val _sql: String = "SELECT * FROM users"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfLogin: Int = getColumnIndexOrThrow(_stmt, "login")
        val _columnIndexOfPassword: Int = getColumnIndexOrThrow(_stmt, "password")
        val _columnIndexOfFullName: Int = getColumnIndexOrThrow(_stmt, "fullName")
        val _columnIndexOfIsAdmin: Int = getColumnIndexOrThrow(_stmt, "isAdmin")
        val _columnIndexOfAvatarBase64: Int = getColumnIndexOrThrow(_stmt, "avatarBase64")
        val _result: MutableList<User> = mutableListOf()
        while (_stmt.step()) {
          val _item: User
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpLogin: String
          _tmpLogin = _stmt.getText(_columnIndexOfLogin)
          val _tmpPassword: String
          _tmpPassword = _stmt.getText(_columnIndexOfPassword)
          val _tmpFullName: String
          _tmpFullName = _stmt.getText(_columnIndexOfFullName)
          val _tmpIsAdmin: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsAdmin).toInt()
          _tmpIsAdmin = _tmp != 0
          val _tmpAvatarBase64: String?
          if (_stmt.isNull(_columnIndexOfAvatarBase64)) {
            _tmpAvatarBase64 = null
          } else {
            _tmpAvatarBase64 = _stmt.getText(_columnIndexOfAvatarBase64)
          }
          _item = User(_tmpId,_tmpLogin,_tmpPassword,_tmpFullName,_tmpIsAdmin,_tmpAvatarBase64)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun login(login: String, password: String): User? {
    val _sql: String = "SELECT * FROM users WHERE login = ? AND password = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, login)
        _argIndex = 2
        _stmt.bindText(_argIndex, password)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfLogin: Int = getColumnIndexOrThrow(_stmt, "login")
        val _columnIndexOfPassword: Int = getColumnIndexOrThrow(_stmt, "password")
        val _columnIndexOfFullName: Int = getColumnIndexOrThrow(_stmt, "fullName")
        val _columnIndexOfIsAdmin: Int = getColumnIndexOrThrow(_stmt, "isAdmin")
        val _columnIndexOfAvatarBase64: Int = getColumnIndexOrThrow(_stmt, "avatarBase64")
        val _result: User?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpLogin: String
          _tmpLogin = _stmt.getText(_columnIndexOfLogin)
          val _tmpPassword: String
          _tmpPassword = _stmt.getText(_columnIndexOfPassword)
          val _tmpFullName: String
          _tmpFullName = _stmt.getText(_columnIndexOfFullName)
          val _tmpIsAdmin: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsAdmin).toInt()
          _tmpIsAdmin = _tmp != 0
          val _tmpAvatarBase64: String?
          if (_stmt.isNull(_columnIndexOfAvatarBase64)) {
            _tmpAvatarBase64 = null
          } else {
            _tmpAvatarBase64 = _stmt.getText(_columnIndexOfAvatarBase64)
          }
          _result = User(_tmpId,_tmpLogin,_tmpPassword,_tmpFullName,_tmpIsAdmin,_tmpAvatarBase64)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getUserCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM users"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
