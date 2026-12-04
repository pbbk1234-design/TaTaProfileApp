package com.example.data

import kotlinx.coroutines.flow.Flow

/**
 * ViewModel과 DAO 사이에서 데이터 접근을 추상화하는 Repository 클래스입니다.
 */
class ProfileRepository(private val profileDao: ProfileDao) {

  val allProfiles: Flow<List<ProfileEntity>> = profileDao.getAllProfiles()

  suspend fun insert(profile: ProfileEntity): Long = profileDao.insertProfile(profile)

  suspend fun update(profile: ProfileEntity) = profileDao.updateProfile(profile)

  suspend fun delete(profile: ProfileEntity) = profileDao.deleteProfile(profile)
}
