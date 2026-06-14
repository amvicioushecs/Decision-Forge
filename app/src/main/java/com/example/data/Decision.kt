package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "decisions")
data class Decision(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val timestamp: Long = System.currentTimeMillis(),
    val currentStage: Int = 1,
    
    // Stage 1: Awareness
    val stage1Facts: String = "",
    
    // Stage 2: Ownership
    val stage2Control: String = "",
    val stage2NoControl: String = "",
    
    // Stage 3: Vision
    val stage3VisionScenario: String = "",
    val stage3Timeline: String = "",
    
    // Stage 4: Decision
    val stage4PrimaryOption: String = "",
    val stage4BackupOption: String = "",
    
    // Stage 5: Alignment
    val stage5Actions: String = "",
    val stage5Values: String = "",
    
    // AI Outputs
    val aiBiasCheck: String = "",
    val aiRegretScenarios: String = "",
    val regretScore: Int = 0,
    
    // Status
    val isCompleted: Boolean = false,
    val isAnalyzing: Boolean = false
) {
    fun isStageCompleted(stage: Int): Boolean {
        return when (stage) {
            1 -> title.isNotBlank() && stage1Facts.isNotBlank()
            2 -> stage2Control.isNotBlank() && stage2NoControl.isNotBlank()
            3 -> stage3VisionScenario.isNotBlank() && stage3Timeline.isNotBlank()
            4 -> stage4PrimaryOption.isNotBlank() && stage4BackupOption.isNotBlank()
            5 -> stage5Actions.isNotBlank() && stage5Values.isNotBlank()
            else -> false
        }
    }
}
