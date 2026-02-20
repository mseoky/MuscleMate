// 파일: app/src/main/java/com/example/musclemate/WorkoutAdapter.kt
package com.example.musclemate

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * WorkoutItem 과 클릭 리스너를 받아서 화면에 표시하는 Adapter
 */
class WorkoutAdapter(
    private val items: List<WorkoutRecordActivity.WorkoutItem>,
    private val clickListener: (WorkoutRecordActivity.WorkoutItem) -> Unit,
    private val longClickListener: (WorkoutRecordActivity.WorkoutItem) -> Unit
) : RecyclerView.Adapter<WorkoutAdapter.ViewHolder>() {

    // 1) ViewHolder 정의: item_workout.xml 을 바탕으로 각각의 행을 바인딩
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvExerciseName: TextView = itemView.findViewById(R.id.tv_exercise_name)
        val tvLastWeight: TextView = itemView.findViewById(R.id.tv_last_weight)
        val tvLastReps: TextView = itemView.findViewById(R.id.tv_last_reps)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // item_workout.xml 을 inflate
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workout, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvExerciseName.text = item.name
        holder.tvLastWeight.text = item.lastWeight
        holder.tvLastReps.text = item.lastReps

        // 짧은 클릭
        holder.itemView.setOnClickListener {
            clickListener(item)
        }
        // 롱 클릭
        holder.itemView.setOnLongClickListener {
            longClickListener(item)
            true
        }
    }
}
