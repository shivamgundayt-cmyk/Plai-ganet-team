package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.model.AccessKeyRecordEntity
import com.example.model.AgentConfigEntity
import com.example.model.ChatMessageEntity
import com.example.model.DailyReportEntity
import com.example.model.MediaProjectEntity
import com.example.model.SocialDraftEntity
import com.example.model.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PriyaDao {
    // Tasks
    @Query("SELECT * FROM tasks ORDER BY updatedAt DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity): Long

    @Query("UPDATE tasks SET status = :status, updatedAt = :updatedAt WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: Long, status: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: Long)

    // Agent Configs & Coaching
    @Query("SELECT * FROM agent_configs")
    fun observeAgentConfigs(): Flow<List<AgentConfigEntity>>

    @Query("SELECT * FROM agent_configs WHERE agentId = :agentId")
    suspend fun getAgentConfig(agentId: String): AgentConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgentConfig(config: AgentConfigEntity)

    // Conversations & Meeting Logs
    @Query("SELECT * FROM chat_messages WHERE channelId = :channelId ORDER BY timestamp ASC")
    fun observeMessages(channelId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC LIMIT 50")
    fun observeRecentMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE channelId = :channelId")
    suspend fun clearChannelMessages(channelId: String)

    // Daily Reports
    @Query("SELECT * FROM daily_reports ORDER BY createdAt DESC")
    fun observeDailyReports(): Flow<List<DailyReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyReport(report: DailyReportEntity): Long

    // Access Keys Registry
    @Query("SELECT * FROM access_keys ORDER BY createdAtMillis DESC")
    fun observeAccessKeys(): Flow<List<AccessKeyRecordEntity>>

    @Query("SELECT * FROM access_keys WHERE keyCode = :keyCode LIMIT 1")
    suspend fun findAccessKey(keyCode: String): AccessKeyRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccessKey(record: AccessKeyRecordEntity)

    @Query("UPDATE access_keys SET active = :active WHERE keyCode = :keyCode")
    suspend fun setAccessKeyActive(keyCode: String, active: Boolean)

    // Social Drafts & Approvals
    @Query("SELECT * FROM social_drafts ORDER BY createdAt DESC")
    fun observeSocialDrafts(): Flow<List<SocialDraftEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSocialDraft(draft: SocialDraftEntity): Long

    @Query("UPDATE social_drafts SET status = :status WHERE id = :draftId")
    suspend fun updateSocialDraftStatus(draftId: Long, status: String)

    // Media Studio Projects
    @Query("SELECT * FROM media_projects ORDER BY createdAt DESC")
    fun observeMediaProjects(): Flow<List<MediaProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaProject(project: MediaProjectEntity): Long

    @Query("DELETE FROM media_projects WHERE id = :projectId")
    suspend fun deleteMediaProject(projectId: Long)
}
