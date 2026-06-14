package com.example.a220997_aqil_sirnelson_project2.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a220997_aqil_sirnelson_project2.ReportApplication
import com.example.a220997_aqil_sirnelson_project2.ui.report.ReportEntryViewModel
import com.example.a220997_aqil_sirnelson_project2.ui.report.ReportViewModel
import com.example.a220997_aqil_sirnelson_project2.ui.user.UserViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        // Initializer for UserViewModel
        initializer {
            UserViewModel(
                reportApplication().container.usersRepository,
                reportApplication().container.reportsRepository
            )
        }
        // Initializer for ReportEntryViewModel
        initializer {
            ReportEntryViewModel(reportApplication().container.reportsRepository)
        }

        // Initializer for ReportViewModel
        initializer {
            ReportViewModel(reportApplication().container.reportsRepository)
        }

        // Initializer for ItemDetailsViewModel
//        initializer {
//            ItemDetailsViewModel(
//                this.createSavedStateHandle(),
//                inventoryApplication().container.itemsRepository
//            )
//        }

        // Initializer for HomeViewModel
//        initializer {
//            ListViewModel(
//                orderApplication().container.ordersRepository
//            )
//        }
    }
}

fun CreationExtras.reportApplication(): ReportApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as ReportApplication)