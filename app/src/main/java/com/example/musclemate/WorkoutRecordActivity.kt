// 파일: app/src/main/java/com/example/musclemate/WorkoutRecordActivity.kt
package com.example.musclemate

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musclemate.pref.UserPrefs
import com.example.musclemate.unused.ChartActivity

class WorkoutRecordActivity : AppCompatActivity() {

    // ① 데이터 클래스: 각 행에 표시할 정보
    data class WorkoutItem(
        val name: String,
        var lastWeight: String,
        var lastReps: String
    )

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WorkoutAdapter
    private lateinit var dbHelper: WorkoutDbHelper

    // 종목 리스트
    private val exerciseList = listOf(
        "바벨 스쿼트",
        "벤치프레스",
        "데드리프트",
        "바벨 로우",
        "밀리터리 프레스"
    )
    private val itemList = mutableListOf<WorkoutItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_record)
        supportActionBar?.title = "운동 기록"

        // DB 헬퍼 인스턴스
        dbHelper = WorkoutDbHelper(this)

        // RecyclerView 세팅
        recyclerView = findViewById(R.id.rv_workouts)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // itemList 초기화: 종목별로 기본값 "-" 세팅
        exerciseList.forEach { name ->
            itemList.add(WorkoutItem(name, "-", "-"))
        }

        // 어댑터 생성: 클릭 리스너, 롱클릭 리스너 설정
        adapter = WorkoutAdapter(
            items = itemList,
            clickListener = { item: WorkoutItem ->
                showInputDialog(item.name)
            },
            longClickListener = { item: WorkoutItem ->
                val email = UserPrefs.loggedInEmail
                if (email.isNullOrEmpty()) {
                    Toast.makeText(this, "로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                    return@WorkoutAdapter
                }
                val intent = Intent(this, ChartActivity::class.java).apply {
                    putExtra("exercise_name", item.name)
                    putExtra("user_email", email)
                }
                startActivity(intent)
            }
        )
        recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        refreshLatestRecords()
    }

    /** ◀️ userEmail(String) 을 꺼내서 DB에서 최신 기록만 가져오는 부분 */
    private fun refreshLatestRecords() {
        val email = UserPrefs.loggedInEmail
        if (email.isNullOrEmpty()) {
            // 로그인 정보 없으면 강제 로그인
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        for ((index, workoutItem) in itemList.withIndex()) {
            // DB 헬퍼에서 (userEmail, exerciseName)으로 최신 한 건만
            val latest = dbHelper.getLatestRecord(email, workoutItem.name)
            if (latest != null) {
                workoutItem.lastWeight = "${latest.weight}kg"
                workoutItem.lastReps = "${latest.reps}회"
            } else {
                workoutItem.lastWeight = "-"
                workoutItem.lastReps = "-"
            }
        }
        adapter.notifyDataSetChanged()
    }

    /** ④ 다이얼로그 호출: weight/reps 입력받아 저장 */
    private fun showInputDialog(exerciseName: String) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_input_record, null, false)
        val etWeight = dialogView.findViewById<EditText>(R.id.et_weight_input)
        val etReps = dialogView.findViewById<EditText>(R.id.et_reps_input)
        val btnSave = dialogView.findViewById<Button>(R.id.btn_save_record)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnSave.setOnClickListener {
            val weightText = etWeight.text.toString().trim()
            val repsText = etReps.text.toString().trim()
            if (weightText.isEmpty() || repsText.isEmpty()) {
                Toast.makeText(this, "모든 값을 입력하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val weight = weightText.toFloatOrNull()
            val reps = repsText.toIntOrNull()
            if (weight == null || reps == null) {
                Toast.makeText(this, "숫자 형식이 올바르지 않습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val email = UserPrefs.loggedInEmail
            if (email.isNullOrEmpty()) {
                Toast.makeText(this, "로그인 정보가 없습니다. 다시 로그인하세요.", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return@setOnClickListener
            }

            // 날짜는 “yyyy-MM-dd” 포맷으로 현재 날짜 구하기
            val todayDate = java.text.SimpleDateFormat(
                "yyyy-MM-dd",
                java.util.Locale.getDefault()
            ).format(java.util.Date())

            // 1RM 계산: weight * (1 + reps/30.0f)
            val oneRm = weight * (1 + reps / 30.0f)

            // DB에 저장: insertWorkout(userEmail, date, exerciseName, weight, reps, oneRm, notes)
            val rowId = dbHelper.insertWorkout(
                userEmail = email,
                date = todayDate,
                exercise = exerciseName,
                weight = weight,
                reps = reps,
                oneRm = oneRm,
                notes = ""
            )
            if (rowId != -1L) {
                Toast.makeText(
                    this,
                    "$exerciseName 기록이 저장되었습니다.\n(1RM: ${"%.1f".format(oneRm)}kg)",
                    Toast.LENGTH_SHORT
                ).show()
                refreshLatestRecords()
            } else {
                Toast.makeText(this, "기록 저장에 실패했습니다.", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        dialog.show()
    }

    /** ⑤ 액션바 메뉴로 “로그아웃” 추가 */
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_workout, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                UserPrefs.logout()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

