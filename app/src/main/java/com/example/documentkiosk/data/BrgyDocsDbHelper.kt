package com.example.documentkiosk.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.documentkiosk.model.DocumentType
import com.example.documentkiosk.model.RequestStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BrgyDocsDbHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_RESIDENTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FULL_NAME TEXT NOT NULL,
                $COL_ADDRESS TEXT NOT NULL,
                $COL_PUROK TEXT NOT NULL,
                $COL_CONTACT_NUMBER TEXT NOT NULL,
                $COL_CREATED_AT INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_REQUESTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_QUEUE_NUMBER TEXT NOT NULL,
                $COL_RESIDENT_ID INTEGER NOT NULL,
                $COL_RESIDENT_NAME TEXT NOT NULL,
                $COL_RESIDENT_ADDRESS TEXT NOT NULL,
                $COL_RESIDENT_PUROK TEXT NOT NULL,
                $COL_RESIDENT_CONTACT TEXT NOT NULL,
                $COL_DOCUMENT_TYPE TEXT NOT NULL,
                $COL_PURPOSE TEXT NOT NULL,
                $COL_STATUS TEXT NOT NULL,
                $COL_REQUEST_DATE TEXT NOT NULL,
                $COL_CREATED_AT INTEGER NOT NULL,
                $COL_UPDATED_AT INTEGER NOT NULL,
                FOREIGN KEY($COL_RESIDENT_ID) REFERENCES $TABLE_RESIDENTS($COL_ID)
            )
            """.trimIndent()
        )

        db.execSQL(
            "CREATE INDEX idx_requests_date ON $TABLE_REQUESTS($COL_REQUEST_DATE)"
        )
        db.execSQL(
            "CREATE INDEX idx_requests_status ON $TABLE_REQUESTS($COL_STATUS)"
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_SETTINGS (
                $COL_SETTING_KEY TEXT PRIMARY KEY,
                $COL_SETTING_VALUE TEXT NOT NULL
            )
            """.trimIndent()
        )

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_REQUESTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RESIDENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SETTINGS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        db.beginTransaction()
        try {
            val pinValues = ContentValues().apply {
                put(COL_SETTING_KEY, KEY_STAFF_PIN)
                put(COL_SETTING_VALUE, DEFAULT_STAFF_PIN)
            }
            db.insert(TABLE_SETTINGS, null, pinValues)

            val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val now = System.currentTimeMillis()
            val todayCal = Calendar.getInstance()
            val todayDate = dateFormatter.format(todayCal.time)

            val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
            val yesterdayDate = dateFormatter.format(yesterdayCal.time)

            val twoDaysAgoCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -2) }
            val twoDaysAgoDate = dateFormatter.format(twoDaysAgoCal.time)

            val sampleSeeds = listOf(
                // Today's queue (5 requests)
                SeedRow(
                    fullName = "Juan Carlo Dela Cruz",
                    address = "118 Mabini St",
                    purok = "Purok 1 - Mabini",
                    contact = "09171234501",
                    docType = DocumentType.BARANGAY_CLEARANCE,
                    purpose = "Local Employment",
                    status = RequestStatus.RELEASED,
                    date = todayDate,
                    queueNumber = "Q-001",
                    offsetMillis = -3_600_000L * 3
                ),
                SeedRow(
                    fullName = "Maria Clara Santos",
                    address = "42 Rizal Ave",
                    purok = "Purok 2 - Rizal",
                    contact = "09182345602",
                    docType = DocumentType.CERTIFICATE_OF_RESIDENCY,
                    purpose = "SSS / PhilHealth / Pag-IBIG",
                    status = RequestStatus.READY_FOR_PICKUP,
                    date = todayDate,
                    queueNumber = "Q-002",
                    offsetMillis = -3_600_000L * 2
                ),
                SeedRow(
                    fullName = "Pedro Miguel Bautista",
                    address = "89 Bonifacio Ext",
                    purok = "Purok 3 - Bonifacio",
                    contact = "09193456703",
                    docType = DocumentType.CERTIFICATE_OF_INDIGENCY,
                    purpose = "Medical / Hospital Assistance",
                    status = RequestStatus.READY_FOR_PICKUP,
                    date = todayDate,
                    queueNumber = "Q-003",
                    offsetMillis = -5_400_000L
                ),
                SeedRow(
                    fullName = "Lorna Mae Villanueva",
                    address = "15 Sampaguita Lane",
                    purok = "Purok 4 - Sampaguita",
                    contact = "09204567804",
                    docType = DocumentType.BARANGAY_CLEARANCE,
                    purpose = "Police / NBI Clearance",
                    status = RequestStatus.APPROVED,
                    date = todayDate,
                    queueNumber = "Q-004",
                    offsetMillis = -2_700_000L
                ),
                SeedRow(
                    fullName = "Mark Anthony Reyes",
                    address = "203 Narra Rd",
                    purok = "Purok 5 - Narra",
                    contact = "09215678905",
                    docType = DocumentType.CERTIFICATE_OF_RESIDENCY,
                    purpose = "School Enrollment",
                    status = RequestStatus.PENDING,
                    date = todayDate,
                    queueNumber = "Q-005",
                    offsetMillis = -900_000L
                ),
                // Yesterday's requests (4 requests)
                SeedRow(
                    fullName = "Teresa Joy Aquino",
                    address = "77 Molave St",
                    purok = "Purok 6 - Molave",
                    contact = "09226789006",
                    docType = DocumentType.CERTIFICATE_OF_INDIGENCY,
                    purpose = "Educational / Scholarship Aid",
                    status = RequestStatus.RELEASED,
                    date = yesterdayDate,
                    queueNumber = "Q-001",
                    offsetMillis = -86_400_000L - 7_200_000L
                ),
                SeedRow(
                    fullName = "Ramon Jose Navarro",
                    address = "12 Bagong Silang Comp",
                    purok = "Purok 7 - Bagong Silang",
                    contact = "09237890107",
                    docType = DocumentType.BARANGAY_CLEARANCE,
                    purpose = "Business Permit Renewal",
                    status = RequestStatus.RELEASED,
                    date = yesterdayDate,
                    queueNumber = "Q-002",
                    offsetMillis = -86_400_000L - 5_400_000L
                ),
                SeedRow(
                    fullName = "Elena Rose Garcia",
                    address = "55 Mabini St",
                    purok = "Purok 1 - Mabini",
                    contact = "09248901208",
                    docType = DocumentType.BARANGAY_CLEARANCE,
                    purpose = "Bank Account / Loan",
                    status = RequestStatus.RELEASED,
                    date = yesterdayDate,
                    queueNumber = "Q-003",
                    offsetMillis = -86_400_000L - 3_600_000L
                ),
                SeedRow(
                    fullName = "Danilo Cruz Mendoza",
                    address = "31 Rizal Ave",
                    purok = "Purok 2 - Rizal",
                    contact = "09259012309",
                    docType = DocumentType.CERTIFICATE_OF_RESIDENCY,
                    purpose = "Passport / DFA Requirement",
                    status = RequestStatus.READY_FOR_PICKUP,
                    date = yesterdayDate,
                    queueNumber = "Q-004",
                    offsetMillis = -86_400_000L - 1_800_000L
                ),
                // Two days ago (3 requests)
                SeedRow(
                    fullName = "Grace Ann Torres",
                    address = "90 Sampaguita Lane",
                    purok = "Purok 4 - Sampaguita",
                    contact = "09260123410",
                    docType = DocumentType.CERTIFICATE_OF_INDIGENCY,
                    purpose = "DSWD AICS Financial Aid",
                    status = RequestStatus.RELEASED,
                    date = twoDaysAgoDate,
                    queueNumber = "Q-001",
                    offsetMillis = -172_800_000L - 6_000_000L
                ),
                SeedRow(
                    fullName = "Jose Luis Ramos",
                    address = "144 Bonifacio Ext",
                    purok = "Purok 3 - Bonifacio",
                    contact = "09271234511",
                    docType = DocumentType.BARANGAY_CLEARANCE,
                    purpose = "Postal / Government ID",
                    status = RequestStatus.RELEASED,
                    date = twoDaysAgoDate,
                    queueNumber = "Q-002",
                    offsetMillis = -172_800_000L - 3_000_000L
                ),
                SeedRow(
                    fullName = "Analyn Flores Castro",
                    address = "64 Narra Rd",
                    purok = "Purok 5 - Narra",
                    contact = "09282345612",
                    docType = DocumentType.CERTIFICATE_OF_RESIDENCY,
                    purpose = "Scholarship Application",
                    status = RequestStatus.RELEASED,
                    date = twoDaysAgoDate,
                    queueNumber = "Q-003",
                    offsetMillis = -172_800_000L - 1_200_000L
                )
            )

            for (row in sampleSeeds) {
                val createdAt = now + row.offsetMillis
                val residentId = db.insert(
                    TABLE_RESIDENTS,
                    null,
                    ContentValues().apply {
                        put(COL_FULL_NAME, row.fullName)
                        put(COL_ADDRESS, row.address)
                        put(COL_PUROK, row.purok)
                        put(COL_CONTACT_NUMBER, row.contact)
                        put(COL_CREATED_AT, createdAt)
                    }
                )
                db.insert(
                    TABLE_REQUESTS,
                    null,
                    ContentValues().apply {
                        put(COL_QUEUE_NUMBER, row.queueNumber)
                        put(COL_RESIDENT_ID, residentId)
                        put(COL_RESIDENT_NAME, row.fullName)
                        put(COL_RESIDENT_ADDRESS, row.address)
                        put(COL_RESIDENT_PUROK, row.purok)
                        put(COL_RESIDENT_CONTACT, row.contact)
                        put(COL_DOCUMENT_TYPE, row.docType.dbValue)
                        put(COL_PURPOSE, row.purpose)
                        put(COL_STATUS, row.status.dbValue)
                        put(COL_REQUEST_DATE, row.date)
                        put(COL_CREATED_AT, createdAt)
                        put(COL_UPDATED_AT, createdAt + 300_000L)
                    }
                )
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private data class SeedRow(
        val fullName: String,
        val address: String,
        val purok: String,
        val contact: String,
        val docType: DocumentType,
        val purpose: String,
        val status: RequestStatus,
        val date: String,
        val queueNumber: String,
        val offsetMillis: Long
    )

    companion object {
        const val DATABASE_NAME = "brgy_docs_kiosk.db"
        const val DATABASE_VERSION = 1

        const val TABLE_RESIDENTS = "residents"
        const val TABLE_REQUESTS = "document_requests"
        const val TABLE_SETTINGS = "staff_settings"

        const val COL_ID = "id"
        const val COL_FULL_NAME = "full_name"
        const val COL_ADDRESS = "address"
        const val COL_PUROK = "purok"
        const val COL_CONTACT_NUMBER = "contact_number"
        const val COL_CREATED_AT = "created_at"

        const val COL_QUEUE_NUMBER = "queue_number"
        const val COL_RESIDENT_ID = "resident_id"
        const val COL_RESIDENT_NAME = "resident_name"
        const val COL_RESIDENT_ADDRESS = "resident_address"
        const val COL_RESIDENT_PUROK = "resident_purok"
        const val COL_RESIDENT_CONTACT = "resident_contact"
        const val COL_DOCUMENT_TYPE = "document_type"
        const val COL_PURPOSE = "purpose"
        const val COL_STATUS = "status"
        const val COL_REQUEST_DATE = "request_date"
        const val COL_UPDATED_AT = "updated_at"

        const val COL_SETTING_KEY = "setting_key"
        const val COL_SETTING_VALUE = "setting_value"

        const val KEY_STAFF_PIN = "staff_pin"
        const val DEFAULT_STAFF_PIN = "1234"
    }
}
