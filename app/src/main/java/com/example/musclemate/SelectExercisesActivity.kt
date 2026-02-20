package com.example.musclemate

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// 예시 데이터 클래스 (실제 프로젝트에 맞게 수정하세요)
data class ExerciseItem(val name: String, var isChecked: Boolean = false)

class SelectExercisesActivity : AppCompatActivity() {

    // 리사이클러뷰 어댑터
    private lateinit var recyclerView: RecyclerView
    private val exerciseList = mutableListOf<ExerciseItem>(
        ExerciseItem("바벨 스쿼트"),
        ExerciseItem("벤치 프레스"),
        ExerciseItem("데드리프트"),
        ExerciseItem("풀업"),
        ExerciseItem("덤벨 컬")
        //— 필요하다면 더 추가
    )
    private lateinit var adapter: ExerciseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_exercises)
        supportActionBar?.title = "운동 종목 선택"

        recyclerView = findViewById(R.id.rv_exercises)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ExerciseAdapter(exerciseList)
        recyclerView.adapter = adapter

        // “완료” 버튼 클릭 시, 선택된 종목만 골라서 다음 화면(WorkoutSession)으로 전달
        findViewById<View>(R.id.btn_done_selection).setOnClickListener {
            val selected = exerciseList.filter { it.isChecked }.map { it.name } as ArrayList<String>
            if (selected.isEmpty()) {
                Toast.makeText(this, "하나 이상의 종목을 선택해주세요.", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, WorkoutSessionActivity::class.java)
                intent.putStringArrayListExtra("selected_exercises", selected)
                startActivity(intent)
            }
        }

        // “커스텀 종목 추가” 버튼 (예시)
        findViewById<View>(R.id.btn_add_custom_exercise).setOnClickListener {
            // 간단히 토스트로만 예시
            Toast.makeText(this, "직접 입력 기능은 추후 구현", Toast.LENGTH_SHORT).show()
        }
    }

    // RecyclerView용 Adapter
    inner class ExerciseAdapter(private val items: List<ExerciseItem>) :
        RecyclerView.Adapter<ExerciseAdapter.ViewHolder>() {

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val nameText: TextView = itemView.findViewById(R.id.tv_exercise_name)
            val checkBox: CheckBox = itemView.findViewById(R.id.check_exercise)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_exercise_selection, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val exercise = items[position]
            holder.nameText.text = exercise.name
            holder.checkBox.isChecked = exercise.isChecked

            // 체크박스 토글 시 리스트 상태 동기화
            holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
                exercise.isChecked = isChecked
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
