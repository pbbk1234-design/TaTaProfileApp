package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProfileEntity
import com.example.ui.theme.MyApplicationTheme

@Composable
fun SelfIntroRoute(
  uiState: ProfileUiState,
  onSelectProfile: (Int) -> Unit,
  onSaveNewProfile: (name: String, department: String, interests: String, dream: String) -> Unit,
  onUpdateProfile:
    (
      original: ProfileEntity, name: String, department: String, interests: String, dream: String,
    ) -> Unit,
  onDeleteProfile: (ProfileEntity) -> Unit,
  onRestoreDefault: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showAddDialog by remember { mutableStateOf(false) }
  var editingProfile by remember { mutableStateOf<ProfileEntity?>(null) }
  var deletingProfile by remember { mutableStateOf<ProfileEntity?>(null) }

  val backgroundBrush =
    Brush.verticalGradient(
      colors =
        listOf(
          MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          MaterialTheme.colorScheme.background,
          MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
        )
    )

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(backgroundBrush)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 24.dp),
    contentAlignment = Alignment.Center,
  ) {
    when (uiState) {
      is ProfileUiState.Loading -> {
        CircularProgressIndicator()
      }

      is ProfileUiState.Ready -> {
        val currentProfile = uiState.selectedProfile
        if (currentProfile == null) {
          EmptyProfileCard(
            onCreateClick = { showAddDialog = true },
            onRestoreDefault = onRestoreDefault,
          )
        } else {
          Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            if (uiState.profiles.size > 1) {
              ProfileSelectorRow(
                profiles = uiState.profiles,
                selectedId = currentProfile.id,
                onSelect = onSelectProfile,
              )
              Spacer(modifier = Modifier.height(12.dp))
            }

            SelfIntroCard(
              profile = currentProfile,
              onAddClick = { showAddDialog = true },
              onEditClick = { editingProfile = currentProfile },
              onDeleteClick = { deletingProfile = currentProfile },
            )
          }
        }
      }
    }
  }

  if (showAddDialog) {
    ProfileFormDialog(
      initialProfile = null,
      onDismiss = { showAddDialog = false },
      onConfirm = { name, dept, interests, dream ->
        onSaveNewProfile(name, dept, interests, dream)
        showAddDialog = false
      },
    )
  }

  editingProfile?.let { target ->
    ProfileFormDialog(
      initialProfile = target,
      onDismiss = { editingProfile = null },
      onConfirm = { name, dept, interests, dream ->
        onUpdateProfile(target, name, dept, interests, dream)
        editingProfile = null
      },
    )
  }

  deletingProfile?.let { target ->
    DeleteConfirmDialog(
      profileName = target.name,
      onDismiss = { deletingProfile = null },
      onConfirmDelete = {
        onDeleteProfile(target)
        deletingProfile = null
      },
    )
  }
}

@Composable
private fun ProfileSelectorRow(
  profiles: List<ProfileEntity>,
  selectedId: Int,
  onSelect: (Int) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = stringResource(R.string.saved_profiles_label),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(bottom = 6.dp),
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(profiles, key = { it.id }) { profile ->
        FilterChip(
          selected = profile.id == selectedId,
          onClick = { onSelect(profile.id) },
          label = { Text(profile.name) },
          modifier = Modifier.testTag("profile_chip_${profile.id}"),
        )
      }
    }
  }
}

@Composable
private fun EmptyProfileCard(onCreateClick: () -> Unit, onRestoreDefault: () -> Unit) {
  ElevatedCard(
    modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp).testTag("empty_profile_card"),
    shape = RoundedCornerShape(28.dp),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(64.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.PersonAdd,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(32.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = stringResource(R.string.empty_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.empty_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(20.dp))
      Button(
        onClick = onCreateClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("create_first_profile_button"),
        shape = RoundedCornerShape(16.dp),
      ) {
        Text(stringResource(R.string.button_create_first))
      }
      Spacer(modifier = Modifier.height(8.dp))
      TextButton(
        onClick = onRestoreDefault,
        modifier = Modifier.testTag("restore_default_button"),
      ) {
        Text(stringResource(R.string.button_restore_default))
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelfIntroCard(
  profile: ProfileEntity,
  onAddClick: () -> Unit,
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit,
) {
  // 각 버튼의 클릭 상태와 칭찬 입력값, 칭찬 목록을 기억하는 상태 변수입니다.
  var isGreeted by remember(profile.id) { mutableStateOf(false) }
  var isDreamVisible by remember(profile.id) { mutableStateOf(false) }
  var isPraiseInputVisible by remember(profile.id) { mutableStateOf(false) }
  var praiseInput by remember(profile.id) { mutableStateOf("") }
  var showEmptyPraiseWarning by remember(profile.id) { mutableStateOf(false) }
  var praiseList by remember(profile.id) { mutableStateOf(listOf<String>()) }

  // 쉼표로 구분된 관심 분야 문자열을 리스트로 나눕니다.
  val interestList =
    remember(profile.interests) {
      profile.interests.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

  fun submitPraise() {
    val trimmed = praiseInput.trim()
    if (trimmed.isNotEmpty()) {
      praiseList = praiseList + trimmed
      praiseInput = ""
      showEmptyPraiseWarning = false
    } else {
      showEmptyPraiseWarning = true
    }
  }

  ElevatedCard(
    modifier = Modifier.fillMaxWidth().testTag("profile_card"),
    shape = RoundedCornerShape(28.dp),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // 상단 배지 + 저장/수정/삭제 액션 버튼
      Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.align(Alignment.CenterStart),
        ) {
          Text(
            text = stringResource(R.string.profile_badge),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }

        Row(
          modifier = Modifier.align(Alignment.CenterEnd),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onAddClick, modifier = Modifier.testTag("add_profile_button")) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = stringResource(R.string.action_add_profile),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(onClick = onEditClick, modifier = Modifier.testTag("edit_profile_button")) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = stringResource(R.string.action_edit_profile),
              tint = MaterialTheme.colorScheme.secondary,
            )
          }
          IconButton(
            onClick = onDeleteClick,
            modifier = Modifier.testTag("delete_profile_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = stringResource(R.string.action_delete_profile),
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 프로필 아바타 이미지
      Image(
        painter = painterResource(id = R.drawable.img_profile_avatar),
        contentDescription = stringResource(R.string.profile_avatar_desc),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.size(116.dp)
            .clip(CircleShape)
            .border(width = 3.dp, color = MaterialTheme.colorScheme.primary, shape = CircleShape),
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 이름 강조 표시
      Text(
        text = profile.name,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = profile.department,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.secondary,
      )

      Spacer(modifier = Modifier.height(20.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(20.dp))

      // 1. 이름 / 2. 학과 정보 행
      InfoRow(
        icon = Icons.Rounded.Person,
        label = stringResource(R.string.label_name),
        value = profile.name,
      )

      Spacer(modifier = Modifier.height(12.dp))

      InfoRow(
        icon = Icons.Rounded.School,
        label = stringResource(R.string.label_department),
        value = profile.department,
      )

      Spacer(modifier = Modifier.height(20.dp))

      // 3. 관심 분야 섹션
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = stringResource(R.string.label_interests),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (interestList.isEmpty()) {
          Text(
            text = stringResource(R.string.no_interests_text),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            interestList.forEachIndexed { index, interest ->
              InterestChip(
                icon =
                  if (index % 2 == 0) Icons.Rounded.AutoAwesome else Icons.Rounded.Smartphone,
                label = interest,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // 4. '인사하기' 버튼
      Button(
        onClick = { isGreeted = true },
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("greet_button"),
        shape = RoundedCornerShape(16.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
      ) {
        Icon(
          imageVector = Icons.Rounded.WavingHand,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.button_greet),
          style = MaterialTheme.typography.titleMedium,
        )
      }

      // 버튼을 누르면 부드럽게 나타나는 '반갑습니다!' 메시지 카드
      AnimatedVisibility(
        visible = isGreeted,
        enter = fadeIn() + expandVertically(animationSpec = spring()),
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth().padding(top = 16.dp).testTag("greeting_message"),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.tertiaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = stringResource(R.string.greeting_message),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stringResource(R.string.greeting_subtext),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // '나의 꿈' 버튼
      OutlinedButton(
        onClick = { isDreamVisible = true },
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("dream_button"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        colors =
          ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
      ) {
        Icon(
          imageVector = Icons.Rounded.RocketLaunch,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.button_dream),
          style = MaterialTheme.typography.titleMedium,
        )
      }

      // '나의 꿈' 버튼을 누르면 Room에 저장된 꿈 내용을 표시하는 카드
      AnimatedVisibility(
        visible = isDreamVisible,
        enter = fadeIn() + expandVertically(animationSpec = spring()),
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth().padding(top = 12.dp).testTag("dream_message"),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        ) {
          Text(
            text = profile.dream.ifBlank { stringResource(R.string.no_dream_text) },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // '칭찬하기' 버튼
      FilledTonalButton(
        onClick = {
          if (!isPraiseInputVisible) {
            isPraiseInputVisible = true
          } else {
            submitPraise()
          }
        },
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("praise_button"),
        shape = RoundedCornerShape(16.dp),
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          ),
      ) {
        Icon(
          imageVector = Icons.Rounded.ThumbUp,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.button_praise),
          style = MaterialTheme.typography.titleMedium,
        )
      }

      // '칭찬하기' 버튼을 누르면 나타나는 칭찬 입력 칸
      AnimatedVisibility(
        visible = isPraiseInputVisible,
        enter = fadeIn() + expandVertically(animationSpec = spring()),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
          OutlinedTextField(
            value = praiseInput,
            onValueChange = {
              praiseInput = it
              if (showEmptyPraiseWarning && it.isNotBlank()) {
                showEmptyPraiseWarning = false
              }
            },
            label = { Text(stringResource(R.string.praise_input_label)) },
            placeholder = { Text(stringResource(R.string.praise_input_placeholder)) },
            isError = showEmptyPraiseWarning,
            supportingText =
              if (showEmptyPraiseWarning) {
                { Text(stringResource(R.string.praise_empty_warning)) }
              } else {
                null
              },
            trailingIcon = {
              IconButton(
                onClick = { submitPraise() },
                modifier = Modifier.testTag("praise_submit_icon"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Send,
                  contentDescription = stringResource(R.string.praise_submit_desc),
                )
              }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submitPraise() }),
            maxLines = 3,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("praise_input"),
          )
        }
      }

      // 등록된 칭찬들이 차례대로 나열되는 목록
      AnimatedVisibility(
        visible = praiseList.isNotEmpty(),
        enter = fadeIn() + expandVertically(animationSpec = spring()),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(top = 16.dp).testTag("praise_list"),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.praise_list_title, praiseList.size),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          praiseList.forEachIndexed { index, praise ->
            Surface(
              modifier = Modifier.fillMaxWidth().testTag("praise_item_$index"),
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                  modifier = Modifier.size(28.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Rounded.Favorite,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "${index + 1}. $praise",
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        modifier = Modifier.size(38.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
fun InterestChip(icon: ImageVector, label: String) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.secondaryContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
  }
}

@Preview(showBackground = true)
@Composable
fun SelfIntroPreview() {
  MyApplicationTheme {
    SelfIntroRoute(
      uiState =
        ProfileUiState.Ready(
          profiles =
            listOf(
              ProfileEntity(
                id = 1,
                name = "박태웅",
                department = "컴퓨터공학과",
                interests = "인공지능, 앱 개발",
                dream = "재밌게 돈 버는것\n하고 싶은것을 하는것",
              )
            ),
          selectedProfile =
            ProfileEntity(
              id = 1,
              name = "박태웅",
              department = "컴퓨터공학과",
              interests = "인공지능, 앱 개발",
              dream = "재밌게 돈 버는것\n하고 싶은것을 하는것",
            ),
        ),
      onSelectProfile = {},
      onSaveNewProfile = { _, _, _, _ -> },
      onUpdateProfile = { _, _, _, _, _ -> },
      onDeleteProfile = {},
      onRestoreDefault = {},
    )
  }
}
