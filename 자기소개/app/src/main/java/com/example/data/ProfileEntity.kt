package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room 데이터베이스의 'profiles' 테이블 구조를 정의하는 Entity 클래스입니다.
 * 각 프로퍼티가 테이블의 열(Column)에 해당합니다.
 */
@Entity(tableName = "profiles")
data class ProfileEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val department: String,
  val interests: String,
  val dream: String,
)
