package com.example.documentkiosk.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.documentkiosk.model.DailyDocumentCount
import com.example.documentkiosk.model.DocumentRequest
import com.example.documentkiosk.model.DocumentType
import com.example.documentkiosk.model.RequestStatus
import com.example.documentkiosk.ui.KioskUiState
import com.example.documentkiosk.ui.components.QueueNumberBadge
import com.example.documentkiosk.ui.components.StatusBadge
import com.example.documentkiosk.ui.components.formatTimeMillis
import com.example.documentkiosk.ui.theme.IceGreyBright
import com.example.documentkiosk.ui.theme.IceGreyMuted
import com.example.documentkiosk.ui.theme.IceGreyOutline
import com.example.documentkiosk.ui.theme.IceGreyPrimary
import com.example.documentkiosk.ui.theme.IceGreySecondary
import com.example.documentkiosk.ui.theme.KioskMonoFamily
import com.example.documentkiosk.ui.theme.ObsidianBase
import com.example.documentkiosk.ui.theme.ObsidianCardHigh
import com.example.documentkiosk.ui.theme.ObsidianElevated
import com.example.documentkiosk.ui.theme.ObsidianSurface
import com.example.documentkiosk.ui.theme.RacingRed
import com.example.documentkiosk.ui.theme.RacingRedBright
import com.example.documentkiosk.ui.theme.RacingRedContainer
import com.example.documentkiosk.ui.theme.StatusApprovedFg
import com.example.documentkiosk.ui.theme.StatusReadyFg
import com.example.documentkiosk.validation.InputValidators

@Composable
fun StaffPortalScreen(
    uiState: KioskUiState,
    isWideLayout: Boolean,
    onPinChange: (String) -> Unit,
    onAppendPinDigit: (String) -> Unit,
    onBackspacePin: () -> Unit,
    onClearPin: () -> Unit,
    onLoginSubmit: () -> Unit,
    onSearchChange: (String) -> Unit,
    onStatusFilterChange: (RequestStatus?) -> Unit,
    onDocTypeFilterChange: (DocumentType?) -> Unit,
    onDateFilterChange: (String?) -> Unit,
    onAdvanceStatus: (DocumentRequest) -> Unit,
    onPreviewCertificate: (DocumentRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!uiState.isStaffAuthenticated) {
        StaffPinLoginView(
            pinInput = uiState.staffPinInput,
            pinWarning = uiState.staffPinWarning,
            pinError = uiState.staffPinError,
            onPinChange = onPinChange,
            onAppendPinDigit = onAppendPinDigit,
            onBackspacePin = onBackspacePin,
            onClearPin = onClearPin,
            onLoginSubmit = onLoginSubmit,
            modifier = modifier
        )
    } else {
        StaffDashboardView(
            uiState = uiState,
            isWideLayout = isWideLayout,
            onSearchChange = onSearchChange,
            onStatusFilterChange = onStatusFilterChange,
            onDocTypeFilterChange = onDocTypeFilterChange,
            onDateFilterChange = onDateFilterChange,
            onAdvanceStatus = onAdvanceStatus,
            onPreviewCertificate = onPreviewCertificate,
            modifier = modifier
        )
    }
}

@Composable
private fun StaffPinLoginView(
    pinInput: String,
    pinWarning: String?,
    pinError: String?,
    onPinChange: (String) -> Unit,
    onAppendPinDigit: (String) -> Unit,
    onBackspacePin: () -> Unit,
    onClearPin: () -> Unit,
    onLoginSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, IceGreyOutline),
            modifier = Modifier.widthIn(max = 440.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(RacingRedContainer)
                        .border(1.5.dp, RacingRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AdminPanelSettings,
                        contentDescription = null,
                        tint = RacingRedBright,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "BARANGAY STAFF ACCESS",
                        style = MaterialTheme.typography.labelMedium,
                        color = RacingRedBright
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enter Staff PIN",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IceGreyBright
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Authorized barangay secretary & clerk access to approve and release requests.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IceGreySecondary,
                        textAlign = TextAlign.Center
                    )
                }

                // PIN Dots Indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        val filled = index < pinInput.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (filled) RacingRed else ObsidianElevated)
                                .border(
                                    1.dp,
                                    if (filled) RacingRedBright else IceGreyOutline,
                                    CircleShape
                                )
                        )
                    }
                    if (pinInput.length > 4) {
                        Text(
                            text = "+${pinInput.length - 4}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RacingRedBright
                        )
                    }
                }

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = onPinChange,
                    label = { Text("Staff PIN (Digits Only)") },
                    placeholder = { Text("Enter 4–6 digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    isError = pinError != null || pinWarning != null,
                    supportingText = {
                        val msg = pinError ?: pinWarning ?: "Demo Staff PIN: 1234"
                        Text(
                            text = msg,
                            color = if (pinError != null || pinWarning != null) {
                                RacingRedBright
                            } else {
                                IceGreySecondary
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onLoginSubmit() }),
                    colors = kioskTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Touch-friendly Kiosk Keypad
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9")
                    )
                    rows.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            row.forEach { digit ->
                                PinKeyButton(
                                    label = digit,
                                    onClick = { onAppendPinDigit(digit) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onClearPin,
                            border = BorderStroke(1.dp, IceGreyOutline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = IceGreySecondary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text("Clear", style = MaterialTheme.typography.labelMedium)
                        }
                        PinKeyButton(
                            label = "0",
                            onClick = { onAppendPinDigit("0") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onBackspacePin,
                            border = BorderStroke(1.dp, IceGreyOutline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = IceGreySecondary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                contentDescription = "Backspace",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = onLoginSubmit,
                    enabled = pinInput.length >= 4 && pinInput.length <= InputValidators.PIN_MAX_LENGTH,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RacingRed,
                        contentColor = IceGreyBright,
                        disabledContainerColor = ObsidianCardHigh,
                        disabledContentColor = IceGreyMuted
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LockOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unlock Staff Portal", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, IceGreyOutline),
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = KioskMonoFamily),
                color = IceGreyBright
            )
        }
    }
}

@Composable
private fun StaffDashboardView(
    uiState: KioskUiState,
    isWideLayout: Boolean,
    onSearchChange: (String) -> Unit,
    onStatusFilterChange: (RequestStatus?) -> Unit,
    onDocTypeFilterChange: (DocumentType?) -> Unit,
    onDateFilterChange: (String?) -> Unit,
    onAdvanceStatus: (DocumentRequest) -> Unit,
    onPreviewCertificate: (DocumentRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(if (isWideLayout) 20.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Daily Counts per Document Type Section
        DailyCountsSection(
            dateLabel = uiState.dailyCountsDate,
            todayDate = uiState.todayDate,
            counts = uiState.dailyCounts,
            isWideLayout = isWideLayout
        )

        // Search & Filters Card
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, IceGreyOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.staffSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text("Search past & today's requests by name, queue #, purok, or purpose...")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = IceGreySecondary
                        )
                    },
                    trailingIcon = {
                        if (uiState.staffSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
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

                // Date Filter Row (Supports searching past requests!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = IceGreySecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Date:",
                        style = MaterialTheme.typography.labelMedium,
                        color = IceGreySecondary
                    )
                    FilterChip(
                        selected = uiState.staffDateFilter == null,
                        onClick = { onDateFilterChange(null) },
                        label = { Text("All Dates (History)") },
                        colors = queueFilterChipColors(),
                        border = queueFilterChipBorder(uiState.staffDateFilter == null)
                    )
                    uiState.availableDates.forEach { date ->
                        val selected = uiState.staffDateFilter == date
                        val label = if (date == uiState.todayDate) "Today ($date)" else date
                        FilterChip(
                            selected = selected,
                            onClick = { onDateFilterChange(date) },
                            label = { Text(label) },
                            colors = queueFilterChipColors(),
                            border = queueFilterChipBorder(selected)
                        )
                    }
                }

                // Status & Document Type Filters
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Status:",
                        style = MaterialTheme.typography.labelMedium,
                        color = IceGreySecondary
                    )
                    FilterChip(
                        selected = uiState.staffStatusFilter == null,
                        onClick = { onStatusFilterChange(null) },
                        label = { Text("All") },
                        colors = queueFilterChipColors(),
                        border = queueFilterChipBorder(uiState.staffStatusFilter == null)
                    )
                    listOf(
                        RequestStatus.PENDING,
                        RequestStatus.APPROVED,
                        RequestStatus.READY_FOR_PICKUP,
                        RequestStatus.RELEASED
                    ).forEach { status ->
                        val selected = uiState.staffStatusFilter == status
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onStatusFilterChange(if (selected) null else status)
                            },
                            label = { Text(status.label) },
                            colors = queueFilterChipColors(),
                            border = queueFilterChipBorder(selected)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Doc:",
                        style = MaterialTheme.typography.labelMedium,
                        color = IceGreySecondary
                    )
                    FilterChip(
                        selected = uiState.staffDocTypeFilter == null,
                        onClick = { onDocTypeFilterChange(null) },
                        label = { Text("All Docs") },
                        colors = queueFilterChipColors(),
                        border = queueFilterChipBorder(uiState.staffDocTypeFilter == null)
                    )
                    DocumentType.entries.forEach { docType ->
                        val selected = uiState.staffDocTypeFilter == docType
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onDocTypeFilterChange(if (selected) null else docType)
                            },
                            label = { Text(docType.shortCode) },
                            colors = queueFilterChipColors(),
                            border = queueFilterChipBorder(selected)
                        )
                    }
                }
            }
        }

        // Results header + Request list
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Matching Requests (${uiState.staffRequests.size})",
                style = MaterialTheme.typography.titleMedium,
                color = IceGreyBright
            )
            Text(
                text = "Verify resident ID manually before releasing",
                style = MaterialTheme.typography.bodySmall,
                color = IceGreyMuted
            )
        }

        if (uiState.staffRequests.isEmpty()) {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, IceGreyOutline),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "No document requests match your current search or filters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IceGreyMuted
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.staffRequests, key = { it.id }) { request ->
                    StaffRequestCard(
                        request = request,
                        isWideLayout = isWideLayout,
                        onAdvanceStatus = { onAdvanceStatus(request) },
                        onPreviewCertificate = { onPreviewCertificate(request) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyCountsSection(
    dateLabel: String,
    todayDate: String,
    counts: List<DailyDocumentCount>,
    isWideLayout: Boolean
) {
    val total = counts.sumOf { it.count }
    val dateDisplay = if (dateLabel == todayDate) "Today ($dateLabel)" else dateLabel

    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, IceGreyOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DAILY REQUEST COUNT PER DOCUMENT TYPE",
                        style = MaterialTheme.typography.labelMedium,
                        color = RacingRedBright
                    )
                    Text(
                        text = "Summary for $dateDisplay",
                        style = MaterialTheme.typography.titleSmall,
                        color = IceGreyBright
                    )
                }
                Surface(
                    color = RacingRedContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RacingRed)
                ) {
                    Text(
                        text = "TOTAL: $total",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = KioskMonoFamily),
                        color = IceGreyBright,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (isWideLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    counts.forEach { item ->
                        DailyCountTile(
                            item = item,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    counts.forEach { item ->
                        DailyCountTile(
                            item = item,
                            modifier = Modifier.width(175.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyCountTile(
    item: DailyDocumentCount,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, IceGreyOutline),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.documentType.shortCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = RacingRedBright
                )
                Text(
                    text = item.documentType.title,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = IceGreyPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = item.count.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = KioskMonoFamily),
                color = IceGreyBright
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaffRequestCard(
    request: DocumentRequest,
    isWideLayout: Boolean,
    onAdvanceStatus: () -> Unit,
    onPreviewCertificate: () -> Unit
) {
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, IceGreyOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    QueueNumberBadge(
                        queueNumber = request.queueNumber,
                        highlighted = request.status != RequestStatus.RELEASED
                    )
                    Column {
                        Text(
                            text = request.residentName,
                            style = MaterialTheme.typography.titleMedium,
                            color = IceGreyBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${request.documentType.title} • ${request.requestDate} at ${formatTimeMillis(request.createdAtMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IceGreySecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(status = request.status)
            }

            HorizontalDivider(color = IceGreyOutline.copy(alpha = 0.6f))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Place,
                        contentDescription = null,
                        tint = IceGreyMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${request.residentAddress}, ${request.residentPurok}",
                        style = MaterialTheme.typography.bodySmall,
                        color = IceGreyPrimary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Phone,
                        contentDescription = null,
                        tint = IceGreyMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = request.residentContact,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = KioskMonoFamily),
                        color = IceGreyPrimary
                    )
                }
            }

            Text(
                text = "Purpose: ${request.purpose}",
                style = MaterialTheme.typography.bodyMedium,
                color = IceGreySecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (isWideLayout) Arrangement.End else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPreviewCertificate,
                    border = BorderStroke(1.dp, IceGreyOutline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = IceGreyPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Preview Certificate", style = MaterialTheme.typography.labelMedium)
                }

                if (isWideLayout) {
                    Spacer(modifier = Modifier.width(10.dp))
                }

                val nextLabel = request.status.nextActionLabel
                if (nextLabel != null && request.status.nextStatus != null) {
                    val buttonColor = when (request.status) {
                        RequestStatus.PENDING -> StatusApprovedFg
                        RequestStatus.APPROVED -> StatusReadyFg
                        RequestStatus.READY_FOR_PICKUP -> RacingRed
                        RequestStatus.RELEASED -> IceGreyMuted
                    }
                    val textColor = when (request.status) {
                        RequestStatus.PENDING, RequestStatus.APPROVED -> ObsidianBase
                        else -> IceGreyBright
                    }
                    Button(
                        onClick = onAdvanceStatus,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonColor,
                            contentColor = textColor
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = if (request.status == RequestStatus.READY_FOR_PICKUP) {
                                Icons.Outlined.DoneAll
                            } else {
                                Icons.Outlined.Check
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(nextLabel, style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Surface(
                        color = ObsidianElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, IceGreyOutline)
                    ) {
                        Text(
                            text = "Completed & Released",
                            style = MaterialTheme.typography.labelMedium,
                            color = IceGreyMuted,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
