package com.example.documentkiosk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.example.documentkiosk.model.DocumentRequest
import com.example.documentkiosk.model.DocumentType
import com.example.documentkiosk.model.RequestStatus
import com.example.documentkiosk.ui.BrgyDocsApp
import com.example.documentkiosk.ui.KioskUiState
import com.example.documentkiosk.ui.screens.ResidentKioskScreen
import com.example.documentkiosk.ui.theme.DocumentKIOSKTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            DocumentKIOSKTheme {
                BrgyDocsApp()
            }
        }
    }
}

@Preview(name = "BrgyDocs Tablet Kiosk", device = Devices.TABLET, showBackground = true)
@Composable
fun BrgyDocsTabletPreview() {
    DocumentKIOSKTheme {
        ResidentKioskScreen(
            uiState = KioskUiState(
                todayDate = "2026-12-14",
                todayRequests = listOf(
                    DocumentRequest(
                        id = 1L,
                        queueNumber = "Q-001",
                        residentId = 1L,
                        residentName = "Maria Clara Santos",
                        residentAddress = "42 Rizal Ave",
                        residentPurok = "Purok 2 - Rizal",
                        residentContact = "09182345602",
                        documentType = DocumentType.CERTIFICATE_OF_RESIDENCY,
                        purpose = "SSS / PhilHealth / Pag-IBIG",
                        status = RequestStatus.READY_FOR_PICKUP,
                        requestDate = "2026-12-14",
                        createdAtMillis = 1765692000000L,
                        updatedAtMillis = 1765692300000L
                    )
                )
            ),
            isWideLayout = true,
            onFullNameChange = {},
            onAddressChange = {},
            onPurokSelected = {},
            onContactNumberChange = {},
            onDocumentTypeSelected = {},
            onPurposeChange = {},
            onClearForm = {},
            onSubmitRequest = {},
            onResidentSearchChange = {},
            onResidentStatusFilterChange = {},
            onPreviewCertificate = {}
        )
    }
}
