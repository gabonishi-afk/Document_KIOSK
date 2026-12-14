package com.example.documentkiosk.model

enum class DocumentType(
    val dbValue: String,
    val title: String,
    val shortCode: String,
    val subtitle: String,
    val commonPurposes: List<String>
) {
    BARANGAY_CLEARANCE(
        dbValue = "BARANGAY_CLEARANCE",
        title = "Barangay Clearance",
        shortCode = "CLR",
        subtitle = "Good moral standing & community clearance",
        commonPurposes = listOf(
            "Local Employment",
            "Police / NBI Clearance",
            "Postal / Government ID",
            "Business Permit Renewal",
            "Bank Account / Loan"
        )
    ),
    CERTIFICATE_OF_RESIDENCY(
        dbValue = "CERTIFICATE_OF_RESIDENCY",
        title = "Certificate of Residency",
        shortCode = "RES",
        subtitle = "Proof of bonafide residence in the barangay",
        commonPurposes = listOf(
            "School Enrollment",
            "Scholarship Application",
            "SSS / PhilHealth / Pag-IBIG",
            "Passport / DFA Requirement",
            "Voter Registration"
        )
    ),
    CERTIFICATE_OF_INDIGENCY(
        dbValue = "CERTIFICATE_OF_INDIGENCY",
        title = "Certificate of Indigency",
        shortCode = "IND",
        subtitle = "Certification for financial, medical, or educational aid",
        commonPurposes = listOf(
            "Medical / Hospital Assistance",
            "DSWD AICS Financial Aid",
            "Educational / Scholarship Aid",
            "Burial Assistance",
            "Legal Aid / PAO"
        )
    );

    companion object {
        fun fromDbValue(value: String): DocumentType {
            return entries.firstOrNull { it.dbValue == value } ?: BARANGAY_CLEARANCE
        }
    }
}

enum class RequestStatus(
    val dbValue: String,
    val label: String,
    val nextActionLabel: String?,
    val nextStatus: RequestStatus?
) {
    RELEASED(
        dbValue = "RELEASED",
        label = "Released",
        nextActionLabel = null,
        nextStatus = null
    ),
    READY_FOR_PICKUP(
        dbValue = "READY_FOR_PICKUP",
        label = "Ready for pickup",
        nextActionLabel = "Mark Released",
        nextStatus = RELEASED
    ),
    APPROVED(
        dbValue = "APPROVED",
        label = "Approved",
        nextActionLabel = "Mark Ready for pickup",
        nextStatus = READY_FOR_PICKUP
    ),
    PENDING(
        dbValue = "PENDING",
        label = "Pending",
        nextActionLabel = "Approve Request",
        nextStatus = APPROVED
    );

    companion object {
        fun fromDbValue(value: String): RequestStatus {
            return entries.firstOrNull { it.dbValue == value } ?: PENDING
        }
    }
}

data class ResidentProfile(
    val id: Long = 0L,
    val fullName: String,
    val address: String,
    val purok: String,
    val contactNumber: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class DocumentRequest(
    val id: Long = 0L,
    val queueNumber: String,
    val residentId: Long,
    val residentName: String,
    val residentAddress: String,
    val residentPurok: String,
    val residentContact: String,
    val documentType: DocumentType,
    val purpose: String,
    val status: RequestStatus,
    val requestDate: String, // yyyy-MM-dd
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

data class DailyDocumentCount(
    val documentType: DocumentType,
    val count: Int
)

data class BarangayInfo(
    val barangayName: String = "Barangay San Isidro",
    val municipality: String = "City of Santa Rosa",
    val province: String = "Province of Laguna",
    val punongBarangay: String = "Hon. Roberto M. Mendoza",
    val barangaySecretary: String = "Elena V. Dela Cruz",
    val hallHours: String = "Mon–Fri • 8:00 AM – 5:00 PM",
    val puroks: List<String> = listOf(
        "Purok 1 - Mabini",
        "Purok 2 - Rizal",
        "Purok 3 - Bonifacio",
        "Purok 4 - Sampaguita",
        "Purok 5 - Narra",
        "Purok 6 - Molave",
        "Purok 7 - Bagong Silang"
    )
)

enum class KioskRole {
    RESIDENT,
    STAFF
}
