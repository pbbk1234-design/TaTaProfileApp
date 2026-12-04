package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProfileEntity

@Composable
fun ProfileFormDialog(
  initialProfile: ProfileEntity?,
  onDismiss: () -> Unit,
  onConfirm: (name: String, department: String, interests: String, dream: String) -> Unit,
) {
  val isEditMode = initialProfile != null
  var name by remember(initialProfile) { mutableStateOf(initialProfile?.name.orEmpty()) }
  var department by remember(initialProfile) {
    mutableStateOf(initialProfile?.department.orEmpty())
  }
  var interests by remember(initialProfile) {
    mutableStateOf(initialProfile?.interests.orEmpty())
  }
  var dream by remember(initialProfile) { mutableStateOf(initialProfile?.dream.orEmpty()) }
  var showValidationError by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text =
          stringResource(
            if (isEditMode) R.string.dialog_edit_title else R.string.dialog_add_title
          ),
        style = MaterialTheme.typography.titleMedium,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            showValidationError = false
          },
          label = { Text(stringResource(R.string.field_name_label)) },
          placeholder = { Text(stringResource(R.string.field_name_placeholder)) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("form_name_input"),
        )

        OutlinedTextField(
          value = department,
          onValueChange = {
            department = it
            showValidationError = false
          },
          label = { Text(stringResource(R.string.field_department_label)) },
          placeholder = { Text(stringResource(R.string.field_department_placeholder)) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("form_department_input"),
        )

        OutlinedTextField(
          value = interests,
          onValueChange = {
            interests = it
            showValidationError = false
          },
          label = { Text(stringResource(R.string.field_interests_label)) },
          placeholder = { Text(stringResource(R.string.field_interests_placeholder)) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("form_interests_input"),
        )

        OutlinedTextField(
          value = dream,
          onValueChange = {
            dream = it
            showValidationError = false
          },
          label = { Text(stringResource(R.string.field_dream_label)) },
          placeholder = { Text(stringResource(R.string.field_dream_placeholder)) },
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("form_dream_input"),
        )

        if (showValidationError) {
          Text(
            text = stringResource(R.string.form_validation_error),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (
            name.isBlank() || department.isBlank() || interests.isBlank() || dream.isBlank()
          ) {
            showValidationError = true
          } else {
            onConfirm(name, department, interests, dream)
          }
        },
        modifier = Modifier.testTag("form_save_button"),
      ) {
        Text(stringResource(if (isEditMode) R.string.button_update else R.string.button_save))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("form_cancel_button")) {
        Text(stringResource(R.string.button_cancel))
      }
    },
  )
}

@Composable
fun DeleteConfirmDialog(
  profileName: String,
  onDismiss: () -> Unit,
  onConfirmDelete: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.dialog_delete_title)) },
    text = { Text(stringResource(R.string.dialog_delete_message, profileName)) },
    confirmButton = {
      Button(
        onClick = onConfirmDelete,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
        modifier = Modifier.testTag("confirm_delete_button"),
      ) {
        Text(stringResource(R.string.button_delete))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_delete_button")) {
        Text(stringResource(R.string.button_cancel))
      }
    },
  )
}
