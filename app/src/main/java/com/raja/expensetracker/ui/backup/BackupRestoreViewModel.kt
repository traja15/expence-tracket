package com.raja.expensetracker.ui.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.raja.expensetracker.data.ExpenseRepository
import com.raja.expensetracker.data.backup.BackupJson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class BackupStatus {
    data object Idle : BackupStatus()
    data object ExportSuccess : BackupStatus()
    data object ImportSuccess : BackupStatus()
    data class Error(val message: String) : BackupStatus()
}

class BackupRestoreViewModel(private val repository: ExpenseRepository) : ViewModel() {

    private val _status = MutableStateFlow<BackupStatus>(BackupStatus.Idle)
    val status: StateFlow<BackupStatus> = _status.asStateFlow()

    fun export(write: suspend (String) -> Unit) {
        viewModelScope.launch {
            try {
                val (categories, expenses) = repository.exportSnapshot()
                val json = BackupJson.export(categories, expenses).toString()
                write(json)
                _status.value = BackupStatus.ExportSuccess
            } catch (e: Exception) {
                _status.value = BackupStatus.Error(e.message ?: "Export failed")
            }
        }
    }

    fun import(json: String) {
        viewModelScope.launch {
            try {
                val payload = BackupJson.parseImport(json)
                repository.replaceAllData(payload.categories, payload.expenses)
                _status.value = BackupStatus.ImportSuccess
            } catch (e: Exception) {
                _status.value = BackupStatus.Error(e.message ?: "Import failed")
            }
        }
    }

    fun clearStatus() {
        _status.value = BackupStatus.Idle
    }

    companion object {
        fun factory(repository: ExpenseRepository) = viewModelFactory {
            initializer { BackupRestoreViewModel(repository) }
        }
    }
}
