package com.example.musclemate

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class WorkoutDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "workouts.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_WORKOUT = "workout"
        const val COL_ID = "id"
        const val COL_EMAIL = "userEmail"
        const val COL_DATE = "date"
        const val COL_EXERCISE = "exerciseName"
        const val COL_WEIGHT = "weight"
        const val COL_REPS = "reps"
        const val COL_ONERM = "oneRm"
        const val COL_NOTES = "notes"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createStmt = """
            CREATE TABLE $TABLE_WORKOUT (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_EMAIL TEXT,
                $COL_DATE TEXT,
                $COL_EXERCISE TEXT,
                $COL_WEIGHT REAL,
                $COL_REPS INTEGER,
                $COL_ONERM REAL,
                $COL_NOTES TEXT
            );
        """.trimIndent()
        db.execSQL(createStmt)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WORKOUT")
        onCreate(db)
    }

    /**
     * 운동 데이터를 삽입하고, 삽입된 row ID를 반환
     */
    fun insertWorkout(
        userEmail: String,
        date: String,
        exercise: String,
        weight: Float,
        reps: Int,
        oneRm: Float,
        notes: String
    ): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_EMAIL, userEmail)
            put(COL_DATE, date)
            put(COL_EXERCISE, exercise)
            put(COL_WEIGHT, weight)
            put(COL_REPS, reps)
            put(COL_ONERM, oneRm)
            put(COL_NOTES, notes)
        }
        return db.insert(TABLE_WORKOUT, null, values)
    }

    /**
     * (추가) userEmail과 exerciseName을 받아 최신 기록 한 건만 반환
     */
    fun getLatestRecord(userEmail: String, exerciseName: String): WorkoutRecord? {
        val db = readableDatabase
        // 날짜 내림차순 정렬 후 첫 번째(최신)만 가져오기
        val cursor = db.query(
            TABLE_WORKOUT,
            null,
            "$COL_EMAIL = ? AND $COL_EXERCISE = ?",
            arrayOf(userEmail, exerciseName),
            null,
            null,
            "$COL_DATE DESC",
            "1"
        )
        var record: WorkoutRecord? = null
        if (cursor.moveToFirst()) {
            val date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE))
            val exercise = cursor.getString(cursor.getColumnIndexOrThrow(COL_EXERCISE))
            val weight = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_WEIGHT))
            val reps = cursor.getInt(cursor.getColumnIndexOrThrow(COL_REPS))
            val oneRm = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_ONERM))
            val notes = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTES))
            record = WorkoutRecord(date, exercise, weight, reps, oneRm, notes)
        }
        cursor.close()
        return record
    }

    /**
     * (추가) userEmail과 exerciseName을 받아서 해당 종목의 모든 기록을 날짜 오름차순으로 반환
     */
    fun getRecordsByExercise(userEmail: String, exerciseName: String): List<WorkoutRecord> {
        val list = mutableListOf<WorkoutRecord>()
        val db = readableDatabase
        // 날짜 오름차순 정렬 (오래된 순 → 최신 순)
        val cursor = db.query(
            TABLE_WORKOUT,
            null,
            "$COL_EMAIL = ? AND $COL_EXERCISE = ?",
            arrayOf(userEmail, exerciseName),
            null,
            null,
            "$COL_DATE ASC"
        )
        while (cursor.moveToNext()) {
            val date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE))
            val exercise = cursor.getString(cursor.getColumnIndexOrThrow(COL_EXERCISE))
            val weight = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_WEIGHT))
            val reps = cursor.getInt(cursor.getColumnIndexOrThrow(COL_REPS))
            val oneRm = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_ONERM))
            val notes = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTES))
            list.add(WorkoutRecord(date, exercise, weight, reps, oneRm, notes))
        }
        cursor.close()
        return list
    }

    /**
     * (기존) userEmail에 해당하는 모든 레코드를 날짜 내림차순으로 반환
     */
    fun getAllWorkoutsByUser(userEmail: String): List<WorkoutRecord> {
        val list = mutableListOf<WorkoutRecord>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_WORKOUT,
            null,
            "$COL_EMAIL = ?",
            arrayOf(userEmail),
            null,
            null,
            "$COL_DATE DESC"
        )
        with(cursor) {
            while (moveToNext()) {
                val date = getString(getColumnIndexOrThrow(COL_DATE))
                val exercise = getString(getColumnIndexOrThrow(COL_EXERCISE))
                val weight = getFloat(getColumnIndexOrThrow(COL_WEIGHT))
                val reps = getInt(getColumnIndexOrThrow(COL_REPS))
                val oneRm = getFloat(getColumnIndexOrThrow(COL_ONERM))
                val notes = getString(getColumnIndexOrThrow(COL_NOTES))
                list.add(WorkoutRecord(date, exercise, weight, reps, oneRm, notes))
            }
            close()
        }
        return list
    }
}

/**
 * 데이터 클래스로, DB에서 불러온 한 건의 운동 기록을 담는 모델
 *
 * date: String 형태(예: "2025-06-06")로 저장됨
 */
data class WorkoutRecord(
    val date: String,
    val exercise: String,
    val weight: Float,
    val reps: Int,
    val oneRm: Float,
    val notes: String?
)
