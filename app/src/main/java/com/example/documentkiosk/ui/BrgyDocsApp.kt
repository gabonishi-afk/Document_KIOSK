package com.example.documentkiosk.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.documentkiosk.model.KioskRole
import com.example.documentkiosk.ui.components.BrgyDocsHeader
import com.example.documentkiosk.ui.components.CertificatePreviewDialog
import com.example.documentkiosk.ui.components.KioskLimitationsDialog
import com.example.documentkiosk.ui.components.QueueTicketIssuedDialog
import com.example.documentkiosk.ui.screens.ResidentKioskScreen
import com.example.documentkiosk.ui.screens.StaffPortalScreen
import com.example.documentkiosk.ui.theme.IceGreyBright
import com.example.documentkiosk.ui.theme.ObsidianBase
import com.example.documentkiosk.ui.theme.ObsidianElevated
import com.example.documentkiosk.ui.theme.RacingRedBright

@Composable
fun BrgyDocsApp(
    viewModel: KioskViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearSnackbar()
    }

    Scaffold(
        containerColor = ObsidianBase,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ObsidianElevated,
                    contentColor = IceGreyBright,
                    actionColor = RacingRedBright
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            val isWideLayout = maxWidth >= 840.dp
            val isCompactHeader = maxWidth < 600.dp

            Column(modifier = Modifier.fillMaxSize()) {
                BrgyDocsHeader(
                    barangayInfo = uiState.barangayInfo,
                    activeRole = uiState.activeRole,
                    isStaffAuthenticated = uiState.isStaffAuthenticated,
                    isCompact = isCompactHeader,
                    onSwitchRole = viewModel::switchRole,
                    onOpenLimitations = { viewModel.setShowLimitationsDialog(true) },
                    onStaffLogout = viewModel::logoutStaff
                )

                when (uiState.activeRole) {
                    KioskRole.RESIDENT -> {
                        ResidentKioskScreen(
                            uiState = uiState,
                            isWideLayout = isWideLayout,
                            onFullNameChange = viewModel::onFullNameChange,
                            onAddressChange = viewModel::onAddressChange,
                            onPurokSelected = viewModel::onPurokSelected,
                            onContactNumberChange = viewModel::onContactNumberChange,
                            onDocumentTypeSelected = viewModel::onDocumentTypeSelected,
                            onPurposeChange = viewModel::onPurposeChange,
                            onClearForm = viewModel::clearForm,
                            onSubmitRequest = viewModel::submitResidentRequest,
                            onResidentSearchChange = viewModel::onResidentSearchChange,
                            onResidentStatusFilterChange = viewModel::onResidentStatusFilterChange,
                            onPreviewCertificate = viewModel::openCertificatePreview,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    KioskRole.STAFF -> {
                        StaffPortalScreen(
                            uiState = uiState,
                            isWideLayout = isWideLayout,
                            onPinChange = viewModel::onStaffPinChange,
                            onAppendPinDigit = viewModel::appendPinDigit,
                            onBackspacePin = viewModel::backspacePinDigit,
                            onClearPin = viewModel::clearPinInput,
                            onLoginSubmit = viewModel::verifyAndLoginStaff,
                            onSearchChange = viewModel::onStaffSearchChange,
                            onStatusFilterChange = viewModel::onStaffStatusFilterChange,
                            onDocTypeFilterChange = viewModel::onStaffDocTypeFilterChange,
                            onDateFilterChange = viewModel::onStaffDateFilterChange,
                            onAdvanceStatus = viewModel::advanceRequestStatus,
                            onPreviewCertificate = viewModel::openCertificatePreview,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    uiState.issuedTicket?.let { ticket ->
        QueueTicketIssuedDialog(
            ticket = ticket,
            onPreviewCertificate = viewModel::openCertificatePreview,
            onDismiss = viewModel::dismissIssuedTicket
        )
    }

    uiState.previewRequest?.let { request ->
        CertificatePreviewDialog(
            request = request,
            barangayInfo = uiState.barangayInfo,
            onDismiss = viewModel::closeCertificatePreview
        )
    }

    if (uiState.showLimitationsDialog) {
        KioskLimitationsDialog(
            barangayInfo = uiState.barangayInfo,
            onDismiss = { viewModel.setShowLimitationsDialog(false) }
        )
    }
}
