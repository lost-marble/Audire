package io.github.falseavarice.listenn.core.data.repo.internals.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.ListeningStatistic
import kotlinx.coroutines.flow.Flow

@Dao
public interface ListeningStatisticDao {

  @Insert
  public suspend fun insert(statistic: ListeningStatistic)

  @Update
  public suspend fun update(statistic: ListeningStatistic)

  @Query(
    """
    SELECT * FROM listening_statistics
    WHERE yearMonth = :yearMonth AND
      ((:bookId IS NOT NULL AND (bookId = :bookId OR bookId = :importKey)) OR
       (:bookId IS NULL AND bookId IS NULL AND bookTitle = :bookTitle))
    ORDER BY id DESC
    """,
  )
  public suspend fun findByBookAndMonth(
    bookId: BookId?,
    importKey: BookId?,
    bookTitle: String,
    yearMonth: String,
  ): List<ListeningStatistic>

  @Query("SELECT * FROM listening_statistics ORDER BY id")
  public fun observeAll(): Flow<List<ListeningStatistic>>

  @Query("SELECT * FROM listening_statistics ORDER BY id")
  public suspend fun getAll(): List<ListeningStatistic>

  @Query("DELETE FROM listening_statistics")
  public suspend fun clearAll()
}
