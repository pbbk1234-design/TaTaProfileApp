package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ProfileEntity
import com.example.data.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileUiState {
  data object Loading : ProfileUiState

  data class Ready(
    val profiles: List<ProfileEntity>,
    val selectedProfile: ProfileEntity?,
  ) : ProfileUiState
}

/**
 * UI와 Repository 사이에서 상태(StateFlow)를 관리하고 저장/조회/수정/삭제 작업을 처리하는 ViewModel입니다.
 */
class SelfIntroViewModel(private val repository: ProfileRepository) : ViewModel() {

  private val selectedProfileId = MutableStateFlow<Int?>(null)

  val uiState: StateFlow<ProfileUiState> =
    combine(repository.allProfiles, selectedProfileId) { profiles, selectedId ->
        val current =
          profiles.firstOrNull { it.id == selectedId } ?: profiles.firstOrNull()
        ProfileUiState.Ready(profiles = profiles, selectedProfile = current)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState.Loading,
      )

  fun selectProfile(profileId: Int) {
    selectedProfileId.value = profileId
  }

  fun saveNewProfile(name: String, department: String, interests: String, dream: String) {
    viewModelScope.launch {
      val newId =
        repository.insert(
          ProfileEntity(
            name = name.trim(),
            department = department.trim(),
            interests = interests.trim(),
            dream = dream.trim(),
          )
        )
      selectedProfileId.value = newId.toInt()
    }
  }

  fun updateProfile(
    original: ProfileEntity,
    name: String,
    department: String,
    interests: String,
    dream: String,
  ) {
    viewModelScope.launch {
      repository.update(
        original.copy(
          name = name.trim(),
          department = department.trim(),
          interests = interests.trim(),
          dream = dream.trim(),
        )
      )
    }
  }

  fun deleteProfile(profile: ProfileEntity) {
    viewModelScope.launch {
      repository.delete(profile)
      if (selectedProfileId.value == profile.id) {
        selectedProfileId.value = null
      }
    }
  }

  fun restoreDefaultProfile() {
    saveNewProfile(
      name = "박태웅",
      department = "컴퓨터공학과",
      interests = "인공지능, 앱 개발",
      dream = "재밌게 돈 버는것\n하고 싶은것을 하는것",
    )
  }
}

class SelfIntroViewModelFactory(private val repository: ProfileRepository) :
  ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(SelfIntroViewModel::class.java)) {
      return SelfIntroViewModel(repository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
