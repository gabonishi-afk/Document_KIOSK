package com.example.documentkiosk.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PrintDisabled
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.documentkiosk.model.BarangayInfo
import com.example.documentkiosk.model.DocumentRequest
import com.example.documentkiosk.model.DocumentType
import com.example.documentkiosk.ui.theme.CertificateInk
import com.example.documentkiosk.ui.theme.CertificateMutedInk
import com.example.documentkiosk.ui.theme.CertificatePaper
import com.example.documentkiosk.ui.theme.CertificateSerifFamily
import com.example.documentkiosk.ui.theme.IceGreyBright
import com.example.documentkiosk.ui.theme.IceGreyOutline
import com.example.documentkiosk.ui.theme.IceGreySecondary
import com.example.documentkiosk.ui.theme.KioskMonoFamily
import com.example.documentkiosk.ui.theme.ObsidianElevated
import com.example.documentkiosk.ui.theme.ObsidianSurface
import com.example.documentkiosk.ui.theme.RacingRed
import com.example.documentkiosk.ui.theme.RacingRedBright
import com.example.documentkiosk.ui.theme.RacingRedContainer

@Composable
fun CertificatePreviewDialog(
    request: DocumentRequest,
    barangayInfo: BarangayInfo,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, IceGreyOutline),
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 680.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dialog Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QueueNumberBadge(queueNumber = request.queueNumber, highlighted = true)
                        Column {
                            Text(
                                text = "Certificate Preview",
                                style = MaterialTheme.typography.titleMedium,
                                color = IceGreyBright
                            )
                            Text(
                                text = "${request.documentType.title} • ${request.status.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = IceGreySecondary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close Preview",
                            tint = IceGreySecondary
                        )
                    }
                }

                // Preview-Only Notice Banner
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
                            imageVector = Icons.Outlined.PrintDisabled,
                            contentDescription = null,
                            tint = RacingRedBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PREVIEW ONLY: This kiosk does not print certificates. Official dry-sealed copy is issued by barangay staff upon ID verification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = IceGreyBright
                        )
                    }
                }

                // Formal Certificate Paper Sheet
                Surface(
                    color = CertificatePaper,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, CertificateInk.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Header
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(RacingRed.copy(alpha = 0.1f))
                                    .border(1.5.dp, RacingRed, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VerifiedUser,
                                    contentDescription = null,
                                    tint = RacingRed,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "REPUBLIC OF THE PHILIPPINES",
                                    fontFamily = CertificateSerifFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CertificateMutedInk,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "${barangayInfo.province} • ${barangayInfo.municipality}",
                                    fontFamily = CertificateSerifFamily,
                                    fontSize = 12.sp,
                                    color = CertificateMutedInk
                                )
                                Text(
                                    text = barangayInfo.barangayName.uppercase(),
                                    fontFamily = CertificateSerifFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CertificateInk
                                )
                                Text(
                                    text = "OFFICE OF THE PUNONG BARANGAY",
                                    fontFamily = CertificateSerifFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RacingRed
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = CertificateInk.copy(alpha = 0.4f), thickness = 1.5.dp)
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = request.documentType.title.uppercase(),
                            fontFamily = CertificateSerifFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CertificateInk,
                            letterSpacing = 1.2.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "TO WHOM IT MAY CONCERN:",
                            fontFamily = CertificateSerifFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CertificateInk,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val bodyText = buildCertificateBody(request, barangayInfo)
                        Text(
                            text = bodyText,
                            fontFamily = CertificateSerifFamily,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = CertificateInk,
                            textAlign = TextAlign.Justify,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = buildAnnotatedString {
                                append("Issued this ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                    append(request.requestDate)
                                }
                                append(" at ${barangayInfo.barangayName}, ${barangayInfo.municipality}, ${barangayInfo.province}.")
                            },
                            fontFamily = CertificateSerifFamily,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = CertificateInk,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        // Signature Block
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "Prepared / Verified by:",
                                    fontFamily = CertificateSerifFamily,
                                    fontSize = 11.sp,
                                    color = CertificateMutedInk
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Text(
                                    text = barangayInfo.barangaySecretary,
                                    fontFamily = CertificateSerifFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CertificateInk
                                )
                                Text(
                                    text = "Barangay Secretary",
                                    fontFamily = CertificateSerifFamily,
                                    fontSize = 11.sp,
                                    color = CertificateMutedInk
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Approved by:",
                                    fontFamily = CertificateSerifFamily,
                                    fontSize = 11.sp,
                                    color = CertificateMutedInk
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Text(
                                    text = barangayInfo.punongBarangay,
                                    fontFamily = CertificateSerifFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CertificateInk
                                )
                                Text(
                                    text = "Punong Barangay",
                                    fontFamily = CertificateSerifFamily,
                                    fontSize = 11.sp,
                                    color = CertificateMutedInk
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = CertificateInk.copy(alpha = 0.25f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Queue #: ${request.queueNumber}",
                                fontFamily = KioskMonoFamily,
                                fontSize = 11.sp,
                                color = CertificateMutedInk
                            )
                            Text(
                                text = "KIOSK PREVIEW • NOT VALID WITHOUT OFFICIAL DRY SEAL",
                                fontFamily = KioskMonoFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = RacingRed
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ObsidianElevated,
                            contentColor = IceGreyBright
                        ),
                        border = BorderStroke(1.dp, IceGreyOutline),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Close Preview")
                    }
                }
            }
        }
    }
}

private fun buildCertificateBody(
    request: DocumentRequest,
    barangayInfo: BarangayInfo
) = buildAnnotatedString {
    append("This is to certify that ")
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
        append(request.residentName.uppercase())
    }
    append(", of legal age, is a bonafide resident of ")
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
        append("${request.residentAddress}, ${request.residentPurok}, ${barangayInfo.barangayName}, ${barangayInfo.municipality}")
    }
    append(". ")

    when (request.documentType) {
        DocumentType.BARANGAY_CLEARANCE -> {
            append(
                "Based on local barangay records, the above-named person is known to be of good moral character and has no derogatory record or pending complaint filed before the Lupong Tagapamayapa of this barangay."
            )
        }
        DocumentType.CERTIFICATE_OF_RESIDENCY -> {
            append(
                "The above-named resident is personally known to reside at the stated address within the territorial jurisdiction of ${barangayInfo.barangayName}."
            )
        }
        DocumentType.CERTIFICATE_OF_INDIGENCY -> {
            append(
                "Based on the assessment of this office, the above-named resident belongs to an indigent family in this barangay and has limited financial means to cover basic or emergency expenses."
            )
        }
    }

    append("\n\nThis certification is being previewed upon the request of the resident for the purpose of ")
    withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)) {
        append(request.purpose)
    }
    append(".")
}
