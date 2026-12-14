package com.example.documentkiosk.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_ADDRESS
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_CONTACT_NUMBER
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_CREATED_AT
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_DOCUMENT_TYPE
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_FULL_NAME
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_ID
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_PUROK
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_PURPOSE
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_QUEUE_NUMBER
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_REQUEST_DATE
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_RESIDENT_ADDRESS
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_RESIDENT_CONTACT
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_RESIDENT_ID
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_RESIDENT_NAME
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_RESIDENT_PUROK
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_SETTING_KEY
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_SETTING_VALUE
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_STATUS
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.COL_UPDATED_AT
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.DEFAULT_STAFF_PIN
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.KEY_STAFF_PIN
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.TABLE_REQUESTS
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.TABLE_RESIDENTS
import com.example.documentkiosk.data.BrgyDocsDbHelper.Companion.TABLE_SETTINGS
import com.example.documentkiosk.model.DailyDocumentCount
import com.example.documentkiosk.model.DocumentRequest
import com.example.documentkiosk.model.DocumentType
import com.example.documentkiosk.model.RequestStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BrgyDocsRepository(context: Context) {

    private val dbHelper = BrgyDocsDbHelper(context.applicationContext)

    fun getTodayDateString(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    suspend fun submitRequest(
        fullName: String,
        address: String,
        purok: String,
        contactNumber: String,
        documentType: DocumentType,
        purpose: String
    ): DocumentRequest = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val now = System.currentTimeMillis()
        val today = getTodayDateString()
        val cleanName = fullName.trim()
        val cleanAddress = address.trim()
        val cleanPurpose = purpose.trim()
        val cleanContact = contactNumber.trim()

        db.beginTransaction()
        try {
            val residentId = upsertResident(db, cleanName, cleanAddress, purok, cleanContact, now)
            val nextSeq = getDailyRequestSequence(db, today)
            val queueNumber = String.format(Locale.US, "Q-%03d", nextSeq)

            val requestId = db.insertOrThrow(
                TABLE_REQUESTS,
                null,
                ContentValues().apply {
                    put(COL_QUEUE_NUMBER, queueNumber)
                    put(COL_RESIDENT_ID, residentId)
                    put(COL_RESIDENT_NAME, cleanName)
                    put(COL_RESIDENT_ADDRESS, cleanAddress)
                    put(COL_RESIDENT_PUROK, purok)
                    put(COL_RESIDENT_CONTACT, cleanContact)
                    put(COL_DOCUMENT_TYPE, documentType.dbValue)
                    put(COL_PURPOSE, cleanPurpose)
                    put(COL_STATUS, RequestStatus.PENDING.dbValue)
                    put(COL_REQUEST_DATE, today)
                    put(COL_CREATED_AT, now)
                    put(COL_UPDATED_AT, now)
                }
            )
            db.setTransactionSuccessful()

            DocumentRequest(
                id = requestId,
                queueNumber = queueNumber,
                residentId = residentId,
                residentName = cleanName,
                residentAddress = cleanAddress,
                residentPurok = purok,
                residentContact = cleanContact,
                documentType = documentType,
                purpose = cleanPurpose,
                status = RequestStatus.PENDING,
                requestDate = today,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        } finally {
            db.endTransaction()
        }
    }

    private fun upsertResident(
        db: android.database.sqlite.SQLiteDatabase,
        fullName: String,
        address: String,
        purok: String,
        contactNumber: String,
        now: Long
    ): Long {
        db.rawQuery(
            "SELECT $COL_ID FROM $TABLE_RESIDENTS WHERE LOWER($COL_FULL_NAME) = LOWER(?) AND $COL_CONTACT_NUMBER = ? LIMIT 1",
            arrayOf(fullName, contactNumber)
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                val existingId = cursor.getLong(0)
                db.update(
                    TABLE_RESIDENTS,
                    ContentValues().apply {
                        put(COL_ADDRESS, address)
                        put(COL_PUROK, purok)
                    },
                    "$COL_ID = ?",
                    arrayOf(existingId.toString())
                )
                return existingId
            }
        }

        return db.insertOrThrow(
            TABLE_RESIDENTS,
            null,
            ContentValues().apply {
                put(COL_FULL_NAME, fullName)
                put(COL_ADDRESS, address)
                put(COL_PUROK, purok)
                put(COL_CONTACT_NUMBER, contactNumber)
                put(COL_CREATED_AT, now)
            }
        )
    }

    private fun getDailyRequestSequence(
        db: android.database.sqlite.SQLiteDatabase,
        date: String
    ): Int {
        db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_REQUESTS WHERE $COL_REQUEST_DATE = ?",
            arrayOf(date)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) + 1 else 1
        }
    }

    suspend fun searchRequests(
        query: String = "",
        statusFilter: RequestStatus? = null,
        documentTypeFilter: DocumentType? = null,
        dateFilter: String? = null
    ): List<DocumentRequest> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val clauses = mutableListOf<String>()
        val args = mutableListOf<String>()

        if (!dateFilter.isNullOrBlank()) {
            clauses.add("$COL_REQUEST_DATE = ?")
            args.add(dateFilter)
        }
        if (statusFilter != null) {
            clauses.add("$COL_STATUS = ?")
            args.add(statusFilter.dbValue)
        }
        if (documentTypeFilter != null) {
            clauses.add("$COL_DOCUMENT_TYPE = ?")
            args.add(documentTypeFilter.dbValue)
        }
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotEmpty()) {
            val likePattern = "%$trimmedQuery%"
            clauses.add(
                "($COL_RESIDENT_NAME LIKE ? OR $COL_QUEUE_NUMBER LIKE ? OR $COL_PURPOSE LIKE ? OR $COL_RESIDENT_PUROK LIKE ? OR $COL_RESIDENT_ADDRESS LIKE ?)"
            )
            repeat(5) { args.add(likePattern) }
        }

        val whereClause = if (clauses.isEmpty()) "" else "WHERE ${clauses.joinToString(" AND ")}"
        val sql = """
            SELECT $COL_ID, $COL_QUEUE_NUMBER, $COL_RESIDENT_ID, $COL_RESIDENT_NAME,
                   $COL_RESIDENT_ADDRESS, $COL_RESIDENT_PUROK, $COL_RESIDENT_CONTACT,
                   $COL_DOCUMENT_TYPE, $COL_PURPOSE, $COL_STATUS, $COL_REQUEST_DATE,
                   $COL_CREATED_AT, $COL_UPDATED_AT
            FROM $TABLE_REQUESTS
            $whereClause
            ORDER BY $COL_REQUEST_DATE DESC, $COL_CREATED_AT DESC
        """.trimIndent()

        val results = mutableListOf<DocumentRequest>()
        db.rawQuery(sql, args.toTypedArray()).use { cursor ->
            while (cursor.moveToNext()) {
                results.add(cursor.toDocumentRequest())
            }
        }
        results
    }

    suspend fun getDailyCountsByType(date: String): List<DailyDocumentCount> =
        withContext(Dispatchers.IO) {
            val db = dbHelper.readableDatabase
            val countsMap = mutableMapOf<DocumentType, Int>()
            DocumentType.entries.forEach { countsMap[it] = 0 }

            db.rawQuery(
                """
                SELECT $COL_DOCUMENT_TYPE, COUNT(*)
                FROM $TABLE_REQUESTS
                WHERE $COL_REQUEST_DATE = ?
                GROUP BY $COL_DOCUMENT_TYPE
                """.trimIndent(),
                arrayOf(date)
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val docType = DocumentType.fromDbValue(cursor.getString(0))
                    countsMap[docType] = cursor.getInt(1)
                }
            }

            DocumentType.entries.map { type ->
                DailyDocumentCount(
                    documentType = type,
                    count = countsMap[type] ?: 0
                )
            }
        }

    suspend fun getAvailableDates(): List<String> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val dates = mutableListOf<String>()
        db.rawQuery(
            "SELECT DISTINCT $COL_REQUEST_DATE FROM $TABLE_REQUESTS ORDER BY $COL_REQUEST_DATE DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                dates.add(cursor.getString(0))
            }
        }
        val today = getTodayDateString()
        if (!dates.contains(today)) {
            dates.add(0, today)
        }
        dates
    }

    suspend fun updateRequestStatus(
        requestId: Long,
        newStatus: RequestStatus
    ): Boolean = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val rows = db.update(
            TABLE_REQUESTS,
            ContentValues().apply {
                put(COL_STATUS, newStatus.dbValue)
                put(COL_UPDATED_AT, System.currentTimeMillis())
            },
            "$COL_ID = ?",
            arrayOf(requestId.toString())
        )
        rows > 0
    }

    suspend fun verifyStaffPin(pin: String): Boolean = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        db.rawQuery(
            "SELECT $COL_SETTING_VALUE FROM $TABLE_SETTINGS WHERE $COL_SETTING_KEY = ? LIMIT 1",
            arrayOf(KEY_STAFF_PIN)
        ).use { cursor ->
            val storedPin = if (cursor.moveToFirst()) cursor.getString(0) else DEFAULT_STAFF_PIN
            pin == storedPin
        }
    }

    private fun Cursor.toDocumentRequest(): DocumentRequest {
        return DocumentRequest(
            id = getLong(getColumnIndexOrThrow(COL_ID)),
            queueNumber = getString(getColumnIndexOrThrow(COL_QUEUE_NUMBER)),
            residentId = getLong(getColumnIndexOrThrow(COL_RESIDENT_ID)),
            residentName = getString(getColumnIndexOrThrow(COL_RESIDENT_NAME)),
            residentAddress = getString(getColumnIndexOrThrow(COL_RESIDENT_ADDRESS)),
            residentPurok = getString(getColumnIndexOrThrow(COL_RESIDENT_PUROK)),
            residentContact = getString(getColumnIndexOrThrow(COL_RESIDENT_CONTACT)),
            documentType = DocumentType.fromDbValue(getString(getColumnIndexOrThrow(COL_DOCUMENT_TYPE))),
            purpose = getString(getColumnIndexOrThrow(COL_PURPOSE)),
            status = RequestStatus.fromDbValue(getString(getColumnIndexOrThrow(COL_STATUS))),
            requestDate = getString(getColumnIndexOrThrow(COL_REQUEST_DATE)),
            createdAtMillis = getLong(getColumnIndexOrThrow(COL_CREATED_AT)),
            updatedAtMillis = getLong(getColumnIndexOrThrow(COL_UPDATED_AT))
        )
    }
}
