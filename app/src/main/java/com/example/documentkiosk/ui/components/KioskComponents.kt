package com.example.documentkiosk.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.documentkiosk.model.BarangayInfo
import com.example.documentkiosk.model.DocumentRequest
import com.example.documentkiosk.model.DocumentType
import com.example.documentkiosk.model.KioskRole
import com.example.documentkiosk.model.RequestStatus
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
import com.example.documentkiosk.ui.theme.StatusApprovedBg
import com.example.documentkiosk.ui.theme.StatusApprovedFg
import com.example.documentkiosk.ui.theme.StatusPendingBg
import com.example.documentkiosk.ui.theme.StatusPendingFg
import com.example.documentkiosk.ui.theme.StatusReadyBg
import com.example.documentkiosk.ui.theme.StatusReadyFg
import com.example.documentkiosk.ui.theme.StatusReleasedBg
import com.example.documentkiosk.ui.theme.StatusReleasedFg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BrgyDocsHeader(
    barangayInfo: BarangayInfo,
    activeRole: KioskRole,
    isStaffAuthenticated: Boolean,
    isCompact: Boolean,
    onSwitchRole: (KioskRole) -> Unit,
    onOpenLimitations: () -> Unit,
    onStaffLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianSurface,
        border = BorderStroke(1.dp, IceGreyOutline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            // Racing red top accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(RacingRed)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isCompact) 14.dp else 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(RacingRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = "BrgyDocs Logo",
                            tint = IceGreyBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "BrgyDocs",
                                style = MaterialTheme.typography.titleLarge,
                                color = IceGreyBright
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = ObsidianCardHigh,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, IceGreyOutline)
                            ) {
                                Text(
                                    text = "OFFLINE KIOSK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IceGreySecondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${barangayInfo.barangayName} • ${barangayInfo.municipality}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IceGreySecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onOpenLimitations) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Kiosk Scope & Limitations",
                            tint = IceGreySecondary
                        )
                    }

                    RoleSwitcherPill(
                        activeRole = activeRole,
                        isStaffAuthenticated = isStaffAuthenticated,
                        isCompact = isCompact,
                        onSwitchRole = onSwitchRole
                    )

                    if (activeRole == KioskRole.STAFF && isStaffAuthenticated) {
                        OutlinedButton(
                            onClick = onStaffLogout,
                            border = BorderStroke(1.dp, RacingRed),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = RacingRedBright
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Lock Staff Mode",
                                modifier = Modifier.size(16.dp)
                            )
                            if (!isCompact) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Lock", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleSwitcherPill(
    activeRole: KioskRole,
    isStaffAuthenticated: Boolean,
    isCompact: Boolean,
    onSwitchRole: (KioskRole) -> Unit
) {
    Surface(
        color = ObsidianElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, IceGreyOutline)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoleTabButton(
                label = if (isCompact) "Resident" else "Resident Kiosk",
                icon = Icons.Outlined.Person,
                selected = activeRole == KioskRole.RESIDENT,
                onClick = { onSwitchRole(KioskRole.RESIDENT) }
            )
            RoleTabButton(
                label = if (isCompact) {
                    if (isStaffAuthenticated) "Staff" else "Staff PIN"
                } else {
                    if (isStaffAuthenticated) "Staff Portal" else "Staff Login"
                },
                icon = Icons.Outlined.AdminPanelSettings,
                selected = activeRole == KioskRole.STAFF,
                onClick = { onSwitchRole(KioskRole.STAFF) }
            )
        }
    }
}

@Composable
private fun RoleTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) RacingRed else Color.Transparent,
        shape = RoundedCornerShape(9.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) IceGreyBright else IceGreySecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) IceGreyBright else IceGreySecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusBadge(
    status: RequestStatus,
    modifier: Modifier = Modifier
) {
    val (fg, bg) = when (status) {
        RequestStatus.PENDING -> StatusPendingFg to StatusPendingBg
        RequestStatus.APPROVED -> StatusApprovedFg to StatusApprovedBg
        RequestStatus.READY_FOR_PICKUP -> StatusReadyFg to StatusReadyBg
        RequestStatus.RELEASED -> StatusReleasedFg to StatusReleasedBg
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = status.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = fg
            )
        }
    }
}

@Composable
fun QueueNumberBadge(
    queueNumber: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Surface(
        color = if (highlighted) RacingRedContainer else ObsidianCardHigh,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) RacingRed else IceGreyOutline
        ),
        modifier = modifier
    ) {
        Text(
            text = queueNumber,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = KioskMonoFamily,
                fontWeight = FontWeight.ExtraBold
            ),
            color = IceGreyBright,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun DocumentTypeCard(
    documentType: DocumentType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (documentType) {
        DocumentType.BARANGAY_CLEARANCE -> Icons.Outlined.Badge
        DocumentType.CERTIFICATE_OF_RESIDENCY -> Icons.Outlined.HomeWork
        DocumentType.CERTIFICATE_OF_INDIGENCY -> Icons.Outlined.VolunteerActivism
    }

    Surface(
        color = if (selected) RacingRedContainer else ObsidianElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) RacingRed else IceGreyOutline
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) RacingRed else ObsidianCardHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = IceGreyBright,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = documentType.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = IceGreyBright
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = documentType.shortCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) RacingRedBright else IceGreyMuted
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = documentType.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = IceGreySecondary
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Selected",
                    tint = RacingRedBright,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun QueueTicketIssuedDialog(
    ticket: DocumentRequest,
    onPreviewCertificate: (DocumentRequest) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, RacingRed)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = RacingRedContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Request Filed",
                            tint = RacingRedBright,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "REQUEST FILED",
                    style = MaterialTheme.typography.labelLarge,
                    color = RacingRedBright
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your Queue Number",
                    style = MaterialTheme.typography.titleMedium,
                    color = IceGreySecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = ObsidianBase,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, RacingRed)
                ) {
                    Text(
                        text = ticket.queueNumber,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = KioskMonoFamily
                        ),
                        color = IceGreyBright,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                StatusBadge(status = ticket.status)
                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    color = ObsidianElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, IceGreyOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TicketDetailRow("Resident", ticket.residentName)
                        TicketDetailRow("Purok", ticket.residentPurok)
                        TicketDetailRow("Document", ticket.documentType.title)
                        TicketDetailRow("Purpose", ticket.purpose)
                        TicketDetailRow("Date", ticket.requestDate)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No SMS alerts are sent. Watch the Kiosk Queue Board and present a valid ID to barangay staff upon pickup.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IceGreySecondary
                )
                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onPreviewCertificate(ticket)
                        },
                        border = BorderStroke(1.dp, IceGreyPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = IceGreyPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Preview")
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RacingRed,
                            contentColor = IceGreyBright
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = IceGreyMuted
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = IceGreyBright,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun KioskLimitationsDialog(
    barangayInfo: BarangayInfo,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, IceGreyOutline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(RacingRedContainer)
                            .border(1.dp, RacingRed, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = RacingRedBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "BrgyDocs Kiosk Scope & Notices",
                            style = MaterialTheme.typography.titleMedium,
                            color = IceGreyBright
                        )
                        Text(
                            text = "${barangayInfo.barangayName} • ${barangayInfo.hallHours}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IceGreySecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = IceGreyOutline)
                Spacer(modifier = Modifier.height(14.dp))

                val notices = listOf(
                    "Offline Single-Tablet Kiosk" to "All resident profiles and document requests are stored locally on this tablet using SQLite.",
                    "Preview Only (No Printing)" to "This kiosk renders an on-screen certificate preview only and does not print physical certificates.",
                    "No Online Payment" to "Any applicable barangay clearance fees are settled manually at the barangay treasury counter.",
                    "No SMS Notifications" to "Residents track their Queue Number directly on the kiosk Queue Board.",
                    "Single Barangay Records" to "Not connected to other barangays, municipal/city hall databases, or national ID registries.",
                    "Manual ID Verification" to "Barangay staff perform face-to-face ID verification before releasing documents."
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    notices.forEach { (title, body) ->
                        Surface(
                            color = ObsidianElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, IceGreyOutline)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IceGreyBright
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IceGreySecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = RacingRedBright)
                    }
                }
            }
        }
    }
}

fun formatTimeMillis(millis: Long): String {
    val formatter = SimpleDateFormat("hh:mm a", Locale.US)
    return formatter.format(Date(millis))
}
