package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.PreferencesRepository
import com.example.data.local.CrmDatabase
import com.example.data.local.LocalCrmRepository
import com.example.ui.screens.LandingPreviewScreen
import com.example.ui.theme.KrinzhCrmTheme
import com.example.util.AdminNotificationHelper
import com.example.util.CrmExcelExporter
import com.example.viewmodel.CrmViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val appContext = context.applicationContext
            val scope = rememberCoroutineScope()

            val viewModel: CrmViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        CrmViewModel(
                            repository = LocalCrmRepository(CrmDatabase.getInstance(appContext).crmDao()),
                            prefsRepository = PreferencesRepository(appContext),
                            notificationHelper = AdminNotificationHelper(appContext)
                        )
                    }
                }
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { /* Handled gracefully by AdminNotificationHelper */ }

            val excelExportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
            ) { uri ->
                if (uri != null) {
                    val snapshot = uiState
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                context.contentResolver.openOutputStream(uri)?.use { out ->
                                    CrmExcelExporter.exportToXlsx(snapshot, out)
                                } ?: error("Не удалось открыть файл для записи")
                            }
                        }
                        result
                            .onSuccess { rows ->
                                viewModel.showMessage("База данных выгружена в Excel (.xlsx): 8 листов, $rows записей")
                            }
                            .onFailure { err ->
                                viewModel.showMessage("Ошибка выгрузки Excel: ${err.message ?: "неизвестная ошибка"}")
                            }
                    }
                }
            }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            val crmSnapshotJson = remember(
                uiState.bookings,
                uiState.clients,
                uiState.courses,
                uiState.vkProducts
            ) {
                viewModel.buildWebCrmSnapshotJson()
            }

            KrinzhCrmTheme(
                darkTheme = uiState.preferences.isDarkTheme,
                userFontScale = uiState.preferences.fontScale
            ) {
                LandingPreviewScreen(
                    crmSnapshotJson = crmSnapshotJson,
                    toastMessage = uiState.toastMessage,
                    onClearToast = viewModel::clearToast,
                    onSubmitWebsiteBooking = viewModel::createBooking,
                    onUpdateBookingStatus = viewModel::updateBookingStatusById,
                    onToggleCourseActive = viewModel::toggleCourseActiveById,
                    onToggleVkProductStock = viewModel::toggleVkProductStockById,
                    onExportExcel = {
                        val stamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(Date())
                        excelExportLauncher.launch("KrinzhCo_CRM_$stamp.xlsx")
                    }
                )
            }
        }
    }
}
