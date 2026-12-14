package com.example.documentkiosk.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.documentkiosk.data.BrgyDocsRepository
import com.example.documentkiosk.model.BarangayInfo
import com.example.documentkiosk.model.DailyDocumentCount
import com.example.documentkiosk.model.DocumentRequest
import com.example.documentkiosk.model.DocumentType
import com.example.documentkiosk.model.KioskRole
import com.example.documentkiosk.model.RequestStatus
import com.example.documentkiosk.validation.InputValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KioskUiState(
    val barangayInfo: BarangayInfo = BarangayInfo(),
    val activeRole: KioskRole = KioskRole.RESIDENT,
    val todayDate: String = "",

    // Resident form
    val fullName: String = "",
    val nameWarning: String? = null,
    val nameError: String? = null,
    val address: String = "",
    val addressError: String? = null,
    val selectedPurok: String = BarangayInfo().puroks.first(),
    val purokError: String? = null,
    val contactNumber: String = "",
    val contactWarning: String? = null,
    val contactError: String? = null,
    val selectedDocumentType: DocumentType = DocumentType.BARANGAY_CLEARANCE,
    val purpose: String = "",
    val purposeError: String? = null,
    val isSubmitting: Boolean = false,
    val issuedTicket: DocumentRequest? = null,

    // Resident queue board
    val todayRequests: List<DocumentRequest> = emptyList(),
    val residentSearchQuery: String = "",
    val residentStatusFilter: RequestStatus? = null,

    // Staff portal
    val isStaffAuthenticated: Boolean = false,
    val staffPinInput: String = "",
    val staffPinWarning: String? = null,
    val staffPinError: String? = null,
    val staffSearchQuery: String = "",
    val staffStatusFilter: RequestStatus? = null,
    val staffDocTypeFilter: DocumentType? = null,
    val staffDateFilter: String? = null, // null means All Dates
    val availableDates: List<String> = emptyList(),
    val staffRequests: List<DocumentRequest> = emptyList(),
    val dailyCountsDate: String = "",
    val dailyCounts: List<DailyDocumentCount> = DocumentType.entries.map { DailyDocumentCount(it, 0) },

    // Modals & feedback
    val previewRequest: DocumentRequest? = null,
    val showLimitationsDialog: Boolean = false,
    val snackbarMessage: String? = null
)

class KioskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BrgyDocsRepository(application)

    private val _uiState = MutableStateFlow(
        KioskUiState(
            todayDate = repository.getTodayDateString(),
            dailyCountsDate = repository.getTodayDateString(),
            staffDateFilter = repository.getTodayDateString()
        )
    )
    val uiState: StateFlow<KioskUiState> = _uiState.asStateFlow()

    init {
        refreshAllData()
    }

    fun refreshAllData() {
        viewModelScope.launch {
            val today = repository.getTodayDateString()
            val todayList = repository.searchRequests(
                query = _uiState.value.residentSearchQuery,
                statusFilter = _uiState.value.residentStatusFilter,
                dateFilter = today
            )
            val dates = repository.getAvailableDates()
            val staffState = _uiState.value
            val countsDate = staffState.dailyCountsDate.ifBlank { today }
            val counts = repository.getDailyCountsByType(countsDate)
            val staffList = repository.searchRequests(
                query = staffState.staffSearchQuery,
                statusFilter = staffState.staffStatusFilter,
                documentTypeFilter = staffState.staffDocTypeFilter,
                dateFilter = staffState.staffDateFilter
            )

            _uiState.update {
                it.copy(
                    todayDate = today,
                    todayRequests = todayList,
                    availableDates = dates,
                    dailyCountsDate = countsDate,
                    dailyCounts = counts,
                    staffRequests = staffList
                )
            }
        }
    }

    fun switchRole(role: KioskRole) {
        _uiState.update {
            it.copy(
                activeRole = role,
                staffPinError = null,
                staffPinWarning = null
            )
        }
        if (role == KioskRole.STAFF) {
            refreshStaffPortal()
        } else {
            refreshResidentQueue()
        }
    }

    // --- Resident Form Input Handlers with Strict Validation ---

    fun onFullNameChange(raw: String) {
        val result = InputValidators.filterNameInput(raw)
        _uiState.update {
            it.copy(
                fullName = result.sanitized,
                nameWarning = result.warningMessage,
                nameError = null
            )
        }
    }

    fun onAddressChange(value: String) {
        _uiState.update {
            it.copy(
                address = value,
                addressError = null
            )
        }
    }

    fun onPurokSelected(purok: String) {
        _uiState.update {
            it.copy(
                selectedPurok = purok,
                purokError = null
            )
        }
    }

    fun onContactNumberChange(raw: String) {
        val result = InputValidators.filterNumericInput(
            raw = raw,
            fieldName = "Contact Number",
            maxLength = InputValidators.CONTACT_MAX_LENGTH
        )
        _uiState.update {
            it.copy(
                contactNumber = result.sanitized,
                contactWarning = result.warningMessage,
                contactError = null
            )
        }
    }

    fun onDocumentTypeSelected(type: DocumentType) {
        _uiState.update {
            it.copy(selectedDocumentType = type)
        }
    }

    fun onPurposeChange(value: String) {
        _uiState.update {
            it.copy(
                purpose = value,
                purposeError = null
            )
        }
    }

    fun clearForm() {
        _uiState.update {
            it.copy(
                fullName = "",
                nameWarning = null,
                nameError = null,
                address = "",
                addressError = null,
                selectedPurok = it.barangayInfo.puroks.first(),
                purokError = null,
                contactNumber = "",
                contactWarning = null,
                contactError = null,
                purpose = "",
                purposeError = null
            )
        }
    }

    fun submitResidentRequest() {
        val state = _uiState.value
        val nameCheck = InputValidators.validateName(state.fullName)
        val addressCheck = InputValidators.validateAddress(state.address)
        val purokCheck = InputValidators.validatePurok(state.selectedPurok)
        val contactCheck = InputValidators.validateContactNumber(state.contactNumber)
        val purposeCheck = InputValidators.validatePurpose(state.purpose)

        if (!nameCheck.isValid || !addressCheck.isValid || !purokCheck.isValid ||
            !contactCheck.isValid || !purposeCheck.isValid
        ) {
            _uiState.update {
                it.copy(
                    nameError = nameCheck.errorMessage,
                    addressError = addressCheck.errorMessage,
                    purokError = purokCheck.errorMessage,
                    contactError = contactCheck.errorMessage,
                    purposeError = purposeCheck.errorMessage
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val created = repository.submitRequest(
                fullName = state.fullName,
                address = state.address,
                purok = state.selectedPurok,
                contactNumber = state.contactNumber,
                documentType = state.selectedDocumentType,
                purpose = state.purpose
            )
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    issuedTicket = created,
                    fullName = "",
                    nameWarning = null,
                    nameError = null,
                    address = "",
                    addressError = null,
                    contactNumber = "",
                    contactWarning = null,
                    contactError = null,
                    purpose = "",
                    purposeError = null
                )
            }
            refreshAllData()
        }
    }

    fun dismissIssuedTicket() {
        _uiState.update { it.copy(issuedTicket = null) }
    }

    // --- Resident Queue Tracking ---

    fun onResidentSearchChange(query: String) {
        _uiState.update { it.copy(residentSearchQuery = query) }
        refreshResidentQueue()
    }

    fun onResidentStatusFilterChange(status: RequestStatus?) {
        _uiState.update { it.copy(residentStatusFilter = status) }
        refreshResidentQueue()
    }

    private fun refreshResidentQueue() {
        viewModelScope.launch {
            val state = _uiState.value
            val list = repository.searchRequests(
                query = state.residentSearchQuery,
                statusFilter = state.residentStatusFilter,
                dateFilter = state.todayDate
            )
            _uiState.update { it.copy(todayRequests = list) }
        }
    }

    // --- Staff PIN Authentication ---

    fun onStaffPinChange(raw: String) {
        val result = InputValidators.filterNumericInput(
            raw = raw,
            fieldName = "PIN",
            maxLength = InputValidators.PIN_MAX_LENGTH
        )
        _uiState.update {
            it.copy(
                staffPinInput = result.sanitized,
                staffPinWarning = result.warningMessage,
                staffPinError = null
            )
        }
    }

    fun appendPinDigit(digit: String) {
        val current = _uiState.value.staffPinInput
        if (current.length < InputValidators.PIN_MAX_LENGTH) {
            onStaffPinChange(current + digit)
        }
    }

    fun backspacePinDigit() {
        val current = _uiState.value.staffPinInput
        if (current.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    staffPinInput = current.dropLast(1),
                    staffPinError = null,
                    staffPinWarning = null
                )
            }
        }
    }

    fun clearPinInput() {
        _uiState.update {
            it.copy(staffPinInput = "", staffPinError = null, staffPinWarning = null)
        }
    }

    fun verifyAndLoginStaff() {
        val pin = _uiState.value.staffPinInput
        val check = InputValidators.validateStaffPin(pin)
        if (!check.isValid) {
            _uiState.update { it.copy(staffPinError = check.errorMessage) }
            return
        }

        viewModelScope.launch {
            val ok = repository.verifyStaffPin(pin)
            if (ok) {
                _uiState.update {
                    it.copy(
                        isStaffAuthenticated = true,
                        staffPinInput = "",
                        staffPinError = null,
                        staffPinWarning = null
                    )
                }
                refreshStaffPortal()
            } else {
                _uiState.update {
                    it.copy(
                        staffPinError = "Incorrect staff PIN. Try demo PIN: 1234",
                        staffPinInput = ""
                    )
                }
            }
        }
    }

    fun logoutStaff() {
        _uiState.update {
            it.copy(
                isStaffAuthenticated = false,
                staffPinInput = "",
                staffPinError = null,
                staffPinWarning = null,
                activeRole = KioskRole.RESIDENT
            )
        }
        refreshResidentQueue()
    }

    // --- Staff Request Management & Search ---

    fun onStaffSearchChange(query: String) {
        _uiState.update { it.copy(staffSearchQuery = query) }
        refreshStaffPortal()
    }

    fun onStaffStatusFilterChange(status: RequestStatus?) {
        _uiState.update { it.copy(staffStatusFilter = status) }
        refreshStaffPortal()
    }

    fun onStaffDocTypeFilterChange(docType: DocumentType?) {
        _uiState.update { it.copy(staffDocTypeFilter = docType) }
        refreshStaffPortal()
    }

    fun onStaffDateFilterChange(date: String?) {
        val countsDate = date ?: _uiState.value.todayDate
        _uiState.update {
            it.copy(
                staffDateFilter = date,
                dailyCountsDate = countsDate
            )
        }
        refreshStaffPortal()
    }

    fun advanceRequestStatus(request: DocumentRequest) {
        val next = request.status.nextStatus ?: return
        updateRequestStatus(request, next)
    }

    fun updateRequestStatus(request: DocumentRequest, targetStatus: RequestStatus) {
        viewModelScope.launch {
            val updated = repository.updateRequestStatus(request.id, targetStatus)
            if (updated) {
                _uiState.update {
                    it.copy(
                        snackbarMessage = "${request.queueNumber} (${request.residentName}) marked ${targetStatus.label}."
                    )
                }
                refreshAllData()
            }
        }
    }

    private fun refreshStaffPortal() {
        viewModelScope.launch {
            val state = _uiState.value
            val countsDate = state.dailyCountsDate.ifBlank { state.todayDate }
            val list = repository.searchRequests(
                query = state.staffSearchQuery,
                statusFilter = state.staffStatusFilter,
                documentTypeFilter = state.staffDocTypeFilter,
                dateFilter = state.staffDateFilter
            )
            val counts = repository.getDailyCountsByType(countsDate)
            val dates = repository.getAvailableDates()
            _uiState.update {
                it.copy(
                    staffRequests = list,
                    dailyCounts = counts,
                    availableDates = dates
                )
            }
        }
    }

    // --- Preview & Dialogs ---

    fun openCertificatePreview(request: DocumentRequest) {
        _uiState.update { it.copy(previewRequest = request) }
    }

    fun closeCertificatePreview() {
        _uiState.update { it.copy(previewRequest = null) }
    }

    fun setShowLimitationsDialog(show: Boolean) {
        _uiState.update { it.copy(showLimitationsDialog = show) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
