package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.entity.CreditTransactionEntity
import com.example.data.local.entity.CreditWalletEntity
import com.example.data.local.entity.SavedScriptEntity
import com.example.data.local.entity.StudioDraftEntity
import com.example.data.local.entity.VideoProjectEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface StudioDraftDao {
    @Query("SELECT * FROM studio_draft WHERE id = 1")
    fun observeDraft(): Flow<StudioDraftEntity?>

    @Query("SELECT * FROM studio_draft WHERE id = 1")
    suspend fun getDraft(): StudioDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDraft(draft: StudioDraftEntity)
}

@Dao
interface VideoProjectDao {
    @Query("SELECT * FROM video_projects ORDER BY createdAt DESC")
    fun observeAllProjects(): Flow<List<VideoProjectEntity>>

    @Query("SELECT * FROM video_projects WHERE id = :id")
    fun observeProject(id: String): Flow<VideoProjectEntity?>

    @Query("SELECT * FROM video_projects WHERE id = :id")
    suspend fun getProject(id: String): VideoProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: VideoProjectEntity)

    @Query(
        """
        UPDATE video_projects 
        SET status = :status, progressPercent = :progress, statusMessage = :statusMessage, 
            remoteJobId = COALESCE(:remoteJobId, remoteJobId), errorMessage = :errorMessage,
            updatedAt = :updatedAt
        WHERE id = :id
        """
    )
    suspend fun updateProgress(
        id: String,
        status: String,
        progress: Int,
        statusMessage: String,
        remoteJobId: String? = null,
        errorMessage: String? = null,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM video_projects WHERE id = :id")
    suspend fun deleteProject(id: String)
}

@Dao
interface SavedScriptDao {
    @Query("SELECT * FROM saved_scripts ORDER BY createdAt DESC")
    fun observeAllScripts(): Flow<List<SavedScriptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScript(script: SavedScriptEntity)

    @Query("DELETE FROM saved_scripts WHERE id = :id")
    suspend fun deleteScript(id: String)
}

@Dao
interface CreditDao {
    @Query("SELECT * FROM credit_wallet WHERE id = 1")
    fun observeWallet(): Flow<CreditWalletEntity?>

    @Query("SELECT * FROM credit_wallet WHERE id = 1")
    suspend fun getWallet(): CreditWalletEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWalletIfAbsent(wallet: CreditWalletEntity): Long

    @Query("UPDATE credit_wallet SET balance = :newBalance WHERE id = 1")
    suspend fun updateBalance(newBalance: Int)

    @Query("SELECT * FROM credit_transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<CreditTransactionEntity>>

    @Query("SELECT * FROM credit_transactions WHERE referenceKey = :referenceKey LIMIT 1")
    suspend fun findTransactionByRef(referenceKey: String): CreditTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(tx: CreditTransactionEntity)

    @Transaction
    suspend fun ensureInitialized(welcomeBonus: Int = 100) {
        val existing = getWallet()
        if (existing == null) {
            insertWalletIfAbsent(CreditWalletEntity(id = 1, balance = welcomeBonus))
            if (findTransactionByRef("welcome_bonus_initial") == null) {
                insertTransaction(
                    CreditTransactionEntity(
                        id = UUID.randomUUID().toString(),
                        referenceKey = "welcome_bonus_initial",
                        type = "WELCOME_BONUS",
                        amountDelta = welcomeBonus,
                        balanceAfter = welcomeBonus,
                        description = "Welcome Studio Credits",
                        projectId = null
                    )
                )
            }
        }
    }

    /**
     * Atomically deducts credits once per unique [referenceKey].
     * Returns true if deducted or already processed for this referenceKey, false if insufficient balance.
     */
    @Transaction
    suspend fun deductCreditsIdempotent(
        referenceKey: String,
        amount: Int,
        projectId: String,
        description: String
    ): Boolean {
        if (amount <= 0) return true
        if (findTransactionByRef(referenceKey) != null) {
            // Already deducted for this exact job; prevent duplicate deduction.
            return true
        }
        val wallet = getWallet() ?: run {
            ensureInitialized()
            getWallet()!!
        }
        if (wallet.balance < amount) {
            return false
        }
        val newBalance = wallet.balance - amount
        updateBalance(newBalance)
        insertTransaction(
            CreditTransactionEntity(
                id = UUID.randomUUID().toString(),
                referenceKey = referenceKey,
                type = "GENERATION_DEDUCTION",
                amountDelta = -amount,
                balanceAfter = newBalance,
                description = description,
                projectId = projectId
            )
        )
        return true
    }
}
