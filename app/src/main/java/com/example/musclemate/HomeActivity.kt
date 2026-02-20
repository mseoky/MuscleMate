// 파일: app/src/main/java/com/example/musclemate/HomeActivity.kt
package com.example.musclemate

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.musclemate.databinding.ActivityHomeBinding
import com.example.musclemate.unused.ChartActivity

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "홈"

        // 1) “운동 기록 보기” 버튼 클릭 → SelectExercisesActivity 로 이동
        binding.btnWorkoutRecord.setOnClickListener {
            startActivity(Intent(this, SelectExercisesActivity::class.java))
        }

        // 2) “차트” 버튼 클릭 → ChartActivity 로 이동 (예시: 기본으로 바벨 스쿼트 전달)
        binding.btnChart.setOnClickListener {
            val intent = Intent(this, ChartActivity::class.java).apply {
                putExtra("exercise_name", "바벨 스쿼트")
                // 필요하다면 loggedInEmail 또는 userId도 전달
                // intent.putExtra("user_email", UserPrefs.loggedInEmail)
            }
            startActivity(intent)
        }

        // 3) “내 정보” 버튼 클릭 → MyInfoActivity 로 이동
        binding.btnMyInfo.setOnClickListener {
            startActivity(Intent(this, MyInfoActivity::class.java))
        }
    }
}
