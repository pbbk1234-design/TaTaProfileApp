package com.example.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * 앱 전체에서 사용하는 Room 데이터베이스 본체입니다.
 * 싱글톤 패턴(getDatabase)으로 앱 실행 중 하나의 DB 인스턴스만 공유합니다.
 */
@Database(entities = [ProfileEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

  abstract fun profileDao(): ProfileDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "self_intro_database",
              )
              .addCallback(InitialProfileCallback)
              .build()
          INSTANCE = instance
          instance
        }
    }

    // 앱을 처음 설치해 데이터베이스가 최초 생성될 때만 기본 프로필을 넣어 줍니다.
    private object InitialProfileCallback : Callback() {
      override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val initialValues =
          ContentValues().apply {
            put("name", "박태웅")
            put("department", "컴퓨터공학과")
            put("interests", "인공지능, 앱 개발")
            put("dream", "재밌게 돈 버는것\n하고 싶은것을 하는것")
          }
        db.insert("profiles", SQLiteDatabase.CONFLICT_REPLACE, initialValues)
      }
    }
  }
}
