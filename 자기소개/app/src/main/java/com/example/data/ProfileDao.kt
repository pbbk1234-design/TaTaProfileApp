package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * 데이터베이스에 접근해 저장(Insert), 조회(Query), 수정(Update), 삭제(Delete) 작업을 수행하는 DAO 인터페이스입니다.
 */
@Dao
interface ProfileDao {

  // 저장된 모든 프로필을 조회합니다. Flow를 반환하므로 데이터가 바뀌면 UI가 자동으로 갱신됩니다.
  @Query("SELECT * FROM profiles ORDER BY id ASC")
  fun getAllProfiles(): Flow<List<ProfileEntity>>

  // 특정 ID의 프로필 하나만 조회합니다.
  @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
  fun getProfileById(id: Int): Flow<ProfileEntity?>

  // 새 프로필을 저장합니다. suspend 키워드로 백그라운드에서 안전하게 실행됩니다.
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProfile(profile: ProfileEntity): Long

  // 기존 프로필 정보를 수정합니다. (PrimaryKey인 id를 기준으로 일치하는 행을 업데이트)
  @Update
  suspend fun updateProfile(profile: ProfileEntity)

  // 프로필 정보를 삭제합니다.
  @Delete
  suspend fun deleteProfile(profile: ProfileEntity)
}
