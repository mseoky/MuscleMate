package com.example.musclemate

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class WorkoutSessionActivity : AppCompatActivity() {

    private lateinit var sessionRoot: LinearLayout
    private lateinit var btnAddWarmup: Button
    private lateinit var btnAddWorking: Button
    private lateinit var containerWarmup: LinearLayout
    private lateinit var containerWorking: LinearLayout
    private lateinit var btnFinishSession: Button

    // 화면으로부터 받아온 운동 종목명 리스트
    private var exerciseNames: ArrayList<String>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_session)
        supportActionBar?.title = "운동 세션 기록"

        // Intent로 넘어온 운동 종목 리스트
        exerciseNames = intent.getStringArrayListExtra("selected_exercises")

        // 루트 레이아웃
        sessionRoot = findViewById(R.id.session_root)

        // Warm-up / Working 세트 컨테이너
        containerWarmup = findViewById(R.id.container_warmup_sets)
        containerWorking = findViewById(R.id.container_working_sets)

        // + 버튼
        btnAddWarmup = findViewById(R.id.btn_add_warmup_set)
        btnAddWorking = findViewById(R.id.btn_add_working_set)

        // 완료 버튼
        btnFinishSession = findViewById(R.id.btn_finish_session)

        // --- 1) 선택된 운동 목록 중 첫 번째 종목을 상단에 표시 (예시) ---
        val firstExercise = exerciseNames?.firstOrNull() ?: "운동 없음"
        findViewById<TextView>(R.id.tv_selected_exercise).text = firstExercise

        // --- 2) Warm-up 세트 추가 버튼 리스너 ---
        btnAddWarmup.setOnClickListener {
            addSetRow(containerWarmup)
        }

        // --- 3) Working 세트 추가 버튼 리스너 ---
        btnAddWorking.setOnClickListener {
            addSetRow(containerWorking)
        }

        // --- 4) 세션 종료(완료) 버튼 리스너 ---
        btnFinishSession.setOnClickListener {
            // 예시로 각 컨테이너에 있는 세트 개수를 보여줌
            val warmupCount = containerWarmup.childCount
            val workingCount = containerWorking.childCount
            Toast.makeText(
                this,
                "Warm-up 세트: $warmupCount 개, Working 세트: $workingCount 개 저장되었습니다.",
                Toast.LENGTH_LONG
            ).show()

            // 실제로 기록을 저장하는 로직을 여기에 추가하면 됩니다.
            finish() // 화면 닫기
        }
    }

    // 세트 입력 UI를 동적으로 추가하는 함수
    private fun addSetRow(parentContainer: LinearLayout) {
        // 뷰 인플레이트
        val view = LayoutInflater.from(this)
            .inflate(R.layout.view_set_input, parentContainer, false)

        // 삭제 버튼 클릭 시 해당 뷰를 제거
        val btnDelete = view.findViewById<ImageButton>(R.id.btn_delete_set)
        btnDelete.setOnClickListener {
            parentContainer.removeView(view)
        }

        parentContainer.addView(view)
    }
}
