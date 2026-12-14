package com.example.documentkiosk.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.documentkiosk.model.DocumentRequest
import com.example.documentkiosk.model.DocumentType
import com.example.documentkiosk.model.RequestStatus
import com.example.documentkiosk.ui.KioskUiState
import com.example.documentkiosk.ui.components.DocumentTypeCard
import com.example.documentkiosk.ui.components.QueueNumberBadge
import com.example.documentkiosk.ui.components.StatusBadge
import com.example.documentkiosk.ui.components.formatTimeMillis
import com.example.documentkiosk.ui.theme.IceGreyBright
import com.example.documentkiosk.ui.theme.IceGreyMuted
import com.example.documentkiosk.ui.theme.IceGreyOutline
import com.example.documentkiosk.ui.theme.IceGreyPrimary
import com.example.documentkiosk.ui.theme.IceGreySecondary
import com.example.documentkiosk.ui.theme.ObsidianBase
import com.example.documentkiosk.ui.theme.ObsidianCardHigh
import com.example.documentkiosk.ui.theme.ObsidianElevated
import com.example.documentkiosk.ui.theme.ObsidianSurface
import com.example.documentkiosk.ui.theme.RacingRed
import com.example.documentkiosk.ui.theme.RacingRedBright
import com.example.documentkiosk.ui.theme.RacingRedContainer
import com.example.documentkiosk.ui.theme.StatusReadyFg

@Composable
fun ResidentKioskScreen(
    uiState: KioskUiState,
    isWideLayout: Boolean,
    onFullNameChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onPurokSelected: (String) -> Unit,
    onContactNumberChange: (String) -> Unit,
    onDocumentTypeSelected: (DocumentType) -> Unit,
    onPurposeChange: (String) -> Unit,
    onClearForm: () -> Unit,
    onSubmitRequest: () -> Unit,
    onResidentSearchChange: (String) -> Unit,
    onResidentStatusFilterChange: (RequestStatus?) -> Unit,
    onPreviewCertificate: (DocumentRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    if (isWideLayout) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ResidentRequestFormPane(
                uiState = uiState,
                onFullNameChange = onFullNameChange,
                onAddressChange = onAddressChange,
                onPurokSelected = onPurokSelected,
                onContactNumberChange = onContactNumberChange,
                onDocumentTypeSelected = onDocumentTypeSelected,
                onPurposeChange = onPurposeChange,
                onClearForm = onClearForm,
                onSubmitRequest = onSubmitRequest,
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight()
            )
            ResidentQueueBoardPane(
                uiState = uiState,
                onResidentSearchChange = onResidentSearchChange,
                onResidentStatusFilterChange = onResidentStatusFilterChange,
                onPreviewCertificate = onPreviewCertificate,
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
            )
        }
    } else {
        var selectedTab by rememberSaveable { mutableIntStateOf(0) }
        Column(modifier = modifier.fillMaxSize()) {
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = ObsidianSurface,
                contentColor = IceGreyBright,
                indicator = {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTab),
                        color = RacingRed,
                        height = 3.dp
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Assignment,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Request", style = MaterialTheme.typography.labelLarge)
                        }
                    },
                    selectedContentColor = IceGreyBright,
                    unselectedContentColor = IceGreySecondary
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ListAlt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Queue Board (${uiState.todayRequests.size})",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    },
                    selectedContentColor = IceGreyBright,
                    unselectedContentColor = IceGreySecondary
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                if (selectedTab == 0) {
                    ResidentRequestFormPane(
                        uiState = uiState,
                        onFullNameChange = onFullNameChange,
                        onAddressChange = onAddressChange,
                        onPurokSelected = onPurokSelected,
                        onContactNumberChange = onContactNumberChange,
                        onDocumentTypeSelected = onDocumentTypeSelected,
                        onPurposeChange = onPurposeChange,
                        onClearForm = onClearForm,
                        onSubmitRequest = onSubmitRequest,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    ResidentQueueBoardPane(
                        uiState = uiState,
                        onResidentSearchChange = onResidentSearchChange,
                        onResidentStatusFilterChange = onResidentStatusFilterChange,
                        onPreviewCertificate = onPreviewCertificate,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ResidentRequestFormPane(
    uiState: KioskUiState,
    onFullNameChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onPurokSelected: (String) -> Unit,
    onContactNumberChange: (String) -> Unit,
    onDocumentTypeSelected: (DocumentType) -> Unit,
    onPurposeChange: (String) -> Unit,
    onClearForm: () -> Unit,
    onSubmitRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    var purokExpanded by remember { mutableStateOf(false) }

    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, IceGreyOutline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section Heading
            Column {
                Text(
                    text = "RESIDENT DOCUMENT REQUEST",
                    style = MaterialTheme.typography.labelMedium,
                    color = RacingRedBright
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Step 1: Resident Profile & Request Form",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IceGreyBright
                )
                Text(
                    text = "Fill out your details below to receive a Queue Number without waiting in line.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IceGreySecondary
                )
            }

            HorizontalDivider(color = IceGreyOutline)

            // Resident Name (Strict: Letters and spaces only)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = uiState.fullName,
                    onValueChange = onFullNameChange,
                    label = { Text("Resident Full Name *") },
                    placeholder = { Text("e.g. Juan Carlo Dela Cruz") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = IceGreySecondary
                        )
                    },
                    singleLine = true,
                    isError = uiState.nameError != null || uiState.nameWarning != null,
                    supportingText = {
                        val message = uiState.nameError
                            ?: uiState.nameWarning
                            ?: "Letters and spaces only — numbers & special characters are blocked."
                        Text(
                            text = message,
                            color = if (uiState.nameError != null || uiState.nameWarning != null) {
                                RacingRedBright
                            } else {
                                IceGreyMuted
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    colors = kioskTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Purok Selector
                ExposedDropdownMenuBox(
                    expanded = purokExpanded,
                    onExpandedChange = { purokExpanded = !purokExpanded }
                ) {
                    OutlinedTextField(
                        value = uiState.selectedPurok,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Purok *") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = purokExpanded)
                        },
                        isError = uiState.purokError != null,
                        supportingText = uiState.purokError?.let { err ->
                            { Text(err, color = RacingRedBright) }
                        },
                        colors = kioskTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = purokExpanded,
                        onDismissRequest = { purokExpanded = false },
                        containerColor = ObsidianElevated
                    ) {
                        uiState.barangayInfo.puroks.forEach { purok ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = purok,
                                        color = IceGreyBright,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                onClick = {
                                    onPurokSelected(purok)
                                    purokExpanded = false
                                }
                            )
                        }
                    }
                }

                // Address
                OutlinedTextField(
                    value = uiState.address,
                    onValueChange = onAddressChange,
                    label = { Text("House No. & Street Address *") },
                    placeholder = { Text("e.g. 118 Mabini St") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = null,
                            tint = IceGreySecondary
                        )
                    },
                    singleLine = true,
                    isError = uiState.addressError != null,
                    supportingText = uiState.addressError?.let { err ->
                        { Text(err, color = RacingRedBright) }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    colors = kioskTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Contact Number (Strict: Digits only)
                OutlinedTextField(
                    value = uiState.contactNumber,
                    onValueChange = onContactNumberChange,
                    label = { Text("Contact Number *") },
                    placeholder = { Text("e.g. 09171234567") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = null,
                            tint = IceGreySecondary
                        )
                    },
                    singleLine = true,
                    isError = uiState.contactError != null || uiState.contactWarning != null,
                    supportingText = {
                        val message = uiState.contactError
                            ?: uiState.contactWarning
                            ?: "Digits only (10–11 digits) — letters & special characters are blocked."
                        Text(
                            text = message,
                            color = if (uiState.contactError != null || uiState.contactWarning != null) {
                                RacingRedBright
                            } else {
                                IceGreyMuted
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    colors = kioskTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (uiState.nameWarning != null || uiState.contactWarning != null) {
                Surface(
                    color = RacingRedContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RacingRed)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = RacingRedBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.nameWarning ?: uiState.contactWarning ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = IceGreyBright
                        )
                    }
                }
            }

            HorizontalDivider(color = IceGreyOutline)

            // Document Type Selection
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Step 2: Select Document Type *",
                    style = MaterialTheme.typography.titleMedium,
                    color = IceGreyBright
                )
                DocumentType.entries.forEach { docType ->
                    DocumentTypeCard(
                        documentType = docType,
                        selected = uiState.selectedDocumentType == docType,
                        onClick = { onDocumentTypeSelected(docType) }
                    )
                }
            }

            // Purpose selection & custom field
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Step 3: Purpose of Request *",
                    style = MaterialTheme.typography.titleMedium,
                    color = IceGreyBright
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.selectedDocumentType.commonPurposes.forEach { preset ->
                        val selected = uiState.purpose == preset
                        FilterChip(
                            selected = selected,
                            onClick = { onPurposeChange(preset) },
                            label = {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianElevated,
                                labelColor = IceGreySecondary,
                                selectedContainerColor = RacingRedContainer,
                                selectedLabelColor = IceGreyBright
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = IceGreyOutline,
                                selectedBorderColor = RacingRed
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.purpose,
                    onValueChange = onPurposeChange,
                    label = { Text("Purpose Details *") },
                    placeholder = { Text("Tap a preset above or type your purpose") },
                    singleLine = true,
                    isError = uiState.purposeError != null,
                    supportingText = uiState.purposeError?.let { err ->
                        { Text(err, color = RacingRedBright) }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    colors = kioskTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Form Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onClearForm,
                    border = BorderStroke(1.dp, IceGreyOutline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = IceGreySecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .weight(0.35f)
                ) {
                    Text("Clear", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onSubmitRequest,
                    enabled = !uiState.isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RacingRed,
                        contentColor = IceGreyBright
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .weight(0.65f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.isSubmitting) "Submitting..." else "Submit & Get Queue #",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ResidentQueueBoardPane(
    uiState: KioskUiState,
    onResidentSearchChange: (String) -> Unit,
    onResidentStatusFilterChange: (RequestStatus?) -> Unit,
    onPreviewCertificate: (DocumentRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    val readyCount = uiState.todayRequests.count { it.status == RequestStatus.READY_FOR_PICKUP }
    val pendingCount = uiState.todayRequests.count { it.status == RequestStatus.PENDING }

    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, IceGreyOutline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LIVE QUEUE BOARD • ${uiState.todayDate}",
                        style = MaterialTheme.typography.labelMedium,
                        color = RacingRedBright
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Today's Queue & Status",
                        style = MaterialTheme.typography.headlineSmall,
                        color = IceGreyBright
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniCounterChip(
                        label = "Ready",
                        count = readyCount,
                        accent = StatusReadyFg
                    )
                    MiniCounterChip(
                        label = "Pending",
                        count = pendingCount,
                        accent = IceGreyPrimary
                    )
                }
            }

            OutlinedTextField(
                value = uiState.residentSearchQuery,
                onValueChange = onResidentSearchChange,
                placeholder = { Text("Search queue # (e.g. Q-002) or resident name") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = IceGreySecondary
                    )
                },
                trailingIcon = {
                    if (uiState.residentSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onResidentSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = "Clear search",
                                tint = IceGreySecondary
                            )
                        }
                    }
                },
                singleLine = true,
                colors = kioskTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Status filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.residentStatusFilter == null,
                    onClick = { onResidentStatusFilterChange(null) },
                    label = { Text("All") },
                    colors = queueFilterChipColors(),
                    border = queueFilterChipBorder(uiState.residentStatusFilter == null)
                )
                listOf(
                    RequestStatus.READY_FOR_PICKUP,
                    RequestStatus.APPROVED,
                    RequestStatus.PENDING,
                    RequestStatus.RELEASED
                ).forEach { status ->
                    val selected = uiState.residentStatusFilter == status
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onResidentStatusFilterChange(if (selected) null else status)
                        },
                        label = { Text(status.label) },
                        colors = queueFilterChipColors(),
                        border = queueFilterChipBorder(selected)
                    )
                }
            }

            if (uiState.todayRequests.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching queue requests for today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IceGreyMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.todayRequests, key = { it.id }) { request ->
                        ResidentQueueCard(
                            request = request,
                            onPreviewCertificate = { onPreviewCertificate(request) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniCounterChip(
    label: String,
    count: Int,
    accent: androidx.compose.ui.graphics.Color
) {
    Surface(
        color = ObsidianElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, IceGreyOutline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = IceGreySecondary
            )
        }
    }
}

@Composable
private fun ResidentQueueCard(
    request: DocumentRequest,
    onPreviewCertificate: () -> Unit
) {
    val isReady = request.status == RequestStatus.READY_FOR_PICKUP
    Surface(
        color = if (isReady) ObsidianCardHigh else ObsidianElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isReady) StatusReadyFg.copy(alpha = 0.6f) else IceGreyOutline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QueueNumberBadge(
                        queueNumber = request.queueNumber,
                        highlighted = isReady || request.status == RequestStatus.PENDING
                    )
                    Column {
                        Text(
                            text = request.residentName,
                            style = MaterialTheme.typography.titleSmall,
                            color = IceGreyBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${request.documentType.title} • ${request.residentPurok}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IceGreySecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                StatusBadge(status = request.status)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Purpose: ${request.purpose} • ${formatTimeMillis(request.createdAtMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = IceGreyMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onPreviewCertificate,
                    border = BorderStroke(1.dp, IceGreyOutline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = IceGreyPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Preview", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun kioskTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = IceGreyBright,
    unfocusedTextColor = IceGreyPrimary,
    focusedContainerColor = ObsidianBase,
    unfocusedContainerColor = ObsidianBase,
    errorContainerColor = ObsidianBase,
    focusedBorderColor = RacingRed,
    unfocusedBorderColor = IceGreyOutline,
    errorBorderColor = RacingRedBright,
    focusedLabelColor = IceGreyBright,
    unfocusedLabelColor = IceGreySecondary,
    errorLabelColor = RacingRedBright,
    cursorColor = RacingRedBright,
    focusedPlaceholderColor = IceGreyMuted,
    unfocusedPlaceholderColor = IceGreyMuted
)

@Composable
fun queueFilterChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = ObsidianElevated,
    labelColor = IceGreySecondary,
    selectedContainerColor = RacingRedContainer,
    selectedLabelColor = IceGreyBright
)

@Composable
fun queueFilterChipBorder(selected: Boolean) = FilterChipDefaults.filterChipBorder(
    enabled = true,
    selected = selected,
    borderColor = IceGreyOutline,
    selectedBorderColor = RacingRed
)
